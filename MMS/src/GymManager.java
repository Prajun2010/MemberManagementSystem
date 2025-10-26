package src;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * GymManager Class (Controller)
 * Extended with Merge Sort and Binary Search implementations for Assessment 3.
 */
public class GymManager {

    private List<Member> members;

    public GymManager() {
        this.members = new ArrayList<>();
    }

    // --- Core Member Management ---
    public void addMember(Member member) {
        this.members.add(member);
    }

    public Member findMemberById(String memberId) {
        return members.stream()
                .filter(m -> m.getMemberId().equalsIgnoreCase(memberId))
                .findFirst()
                .orElse(null);
    }

    public boolean deleteMember(String memberId) {
        return members.removeIf(m -> m.getMemberId().equalsIgnoreCase(memberId));
    }

    public List<Member> getAllMembers() {
        return this.members;
    }

    // --- Advanced Search and Filter Methods (NEW) ---
    public List<Member> findMembersByName(String name) {
        return members.stream()
                .filter(m -> m.getFullName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Member> filterMembersByType(String type) {
        if (type.equalsIgnoreCase("Regular")) {
            return members.stream()
                    .filter(m -> m instanceof RegularMember)
                    .collect(Collectors.toList());
        } else if (type.equalsIgnoreCase("Premium")) {
            return members.stream()
                    .filter(m -> m instanceof PremiumMember)
                    .collect(Collectors.toList());
        }
        return new ArrayList<>(); // Return empty list for invalid type
    }

    public List<Member> findMembersByPerformance(int month, int year, boolean goalAchieved) {
        return members.stream()
                .filter(m -> m.getPerformanceHistory().stream()
                        .anyMatch(p -> p.getMonth() == month && p.getYear() == year && p.wasGoalAchieved() == goalAchieved))
                .collect(Collectors.toList());
    }

    // --- File Handling ---
    public void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Member member : members) {
                writer.write(member.toCsvString());
                writer.newLine();
            }
            System.out.println("Successfully saved " + members.size() + " members to " + filename);
        } catch (IOException e) {
            System.err.println("Error: Could not write to file. " + e.getMessage());
        }
    }

    /**
     * Backward-compatible load.
     */
    public void loadFromFile(String filename) {
        members.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                String[] parts = line.split(",");
                String id = parts[0].trim();
                String name = parts[1].trim();
                String type = parts[2].trim();
                LocalDate joinDate = LocalDate.parse(parts[3].trim());

                Member member;

                if (type.equalsIgnoreCase("Regular")) {
                    member = new RegularMember(id, name, joinDate);
                    // Check if status and performance data is present (new format)
                    if (parts.length > 4) {
                        member.setStatus(MembershipStatus.valueOf(parts[4].trim().toUpperCase()));
                        if (parts.length > 5) {
                            parseAndAddPerformance(member, parts[5]);
                        }
                    }
                } else { // Premium
                    // Old format has fee at index 4. New format has status at 4 and fee at 5.
                    double trainerFee;
                    if (parts.length > 5) { // This indicates the new format with status
                        trainerFee = Double.parseDouble(parts[5].trim());
                        member = new PremiumMember(id, name, joinDate, trainerFee);
                        member.setStatus(MembershipStatus.valueOf(parts[4].trim().toUpperCase()));
                        if (parts.length > 6) {
                            parseAndAddPerformance(member, parts[6]);
                        }
                    } else { // Assume old format without status
                        trainerFee = Double.parseDouble(parts[4].trim());
                        member = new PremiumMember(id, name, joinDate, trainerFee);
                        // Status defaults to ACTIVE in the constructor, which is correct for old data
                    }
                }
                members.add(member);
            }
            System.out.println("Successfully loaded " + members.size() + " members from " + filename);
        } catch (IOException e) {
            System.err.println("Error: File not found or cannot be read. " + e.getMessage());
        } catch (DateTimeParseException | ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
            System.err.println("Error: Data in the file is corrupt or incorrectly formatted. " + e.getMessage());
        }
    }

    private void parseAndAddPerformance(Member member, String performanceData) {
        String[] performanceRecords = performanceData.split("\\|");
        for (String recordStr : performanceRecords) {
            if(recordStr.trim().isEmpty()) continue;
            String[] recordParts = recordStr.split(";");
            int month = Integer.parseInt(recordParts[0]);
            int year = Integer.parseInt(recordParts[1]);
            boolean achieved = Boolean.parseBoolean(recordParts[2]);
            member.addPerformanceRecord(new Performance(month, year, achieved));
        }
    }

    // ============================
    // Sorting & Searching section
    // ============================

    // Public sort methods (they mutate the members list)
    public void sortMembersByName() {
        members = mergeSort(new ArrayList<>(members), Comparator.comparing(m -> m.getFullName().toLowerCase()));
    }

    public void sortMembersByJoinDate() {
        members = mergeSort(new ArrayList<>(members), Comparator.comparing(Member::getJoinDate));
    }

    public void sortMembersByFee() {
        members = mergeSort(new ArrayList<>(members), Comparator.comparingDouble(Member::calculateMonthlyFee));
    }

    // Generic merge sort for List<Member>
    private List<Member> mergeSort(List<Member> list, Comparator<Member> comp) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        List<Member> left = mergeSort(new ArrayList<>(list.subList(0, mid)), comp);
        List<Member> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())), comp);
        return merge(left, right, comp);
    }

    private List<Member> merge(List<Member> left, List<Member> right, Comparator<Member> comp) {
        List<Member> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (comp.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    // Binary search by Member ID — assumes members are sorted by memberId (lexicographic)
    public Member binarySearchById(String memberId) {
        // Ensure sorted by ID
        List<Member> sorted = new ArrayList<>(members);
        sorted = mergeSort(sorted, Comparator.comparing(m -> m.getMemberId().toLowerCase()));

        int left = 0, right = sorted.size() - 1;
        String target = memberId.toLowerCase();
        while (left <= right) {
            int mid = (left + right) / 2;
            String midId = sorted.get(mid).getMemberId().toLowerCase();
            int cmp = midId.compareTo(target);
            if (cmp == 0) return sorted.get(mid);
            if (cmp < 0) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }

    // Binary search by Name (exact full name match) — assumes sorted by full name
    public Member binarySearchByName(String fullName) {
        List<Member> sorted = new ArrayList<>(members);
        sorted = mergeSort(sorted, Comparator.comparing(m -> m.getFullName().toLowerCase()));

        int left = 0, right = sorted.size() - 1;
        String target = fullName.toLowerCase();
        while (left <= right) {
            int mid = (left + right) / 2;
            String midName = sorted.get(mid).getFullName().toLowerCase();
            int cmp = midName.compareTo(target);
            if (cmp == 0) return sorted.get(mid);
            if (cmp < 0) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }

    // Linear search (fallback)
    public Member linearSearchById(String memberId) {
        return members.stream()
                .filter(m -> m.getMemberId().equalsIgnoreCase(memberId))
                .findFirst().orElse(null);
    }

    // Helper to return 2D data for JTable
    public Object[][] getMemberTableData() {
        Object[][] data = new Object[members.size()][7];
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            data[i][0] = m.getMemberType();
            data[i][1] = m.getMemberId();
            data[i][2] = m.getFullName();
            data[i][3] = m.getJoinDate().toString();
            data[i][4] = String.format("$%.2f", m.calculateMonthlyFee());
            data[i][5] = m.getStatus().toString();
            data[i][6] = m.getPerformanceHistory().isEmpty() ? "None" : m.getPerformanceHistory().size() + " rec(s)";
        }
        return data;
    }
}
