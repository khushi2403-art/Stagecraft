package com.stagecraft.service;

import com.stagecraft.model.*;
import java.io.*;
import java.util.*;

/**
 * Handles CSV export and validated CSV import for StageCraft entities
 * using character streams (FileReader/FileWriter, BufferedReader/BufferedWriter).
 */
public class CsvService {
    private final Map<String, Actor> actorMap;
    private final Map<String, CrewMember> crewMap;
    private final List<Expense> expenseList;
    private final Map<String, Equipment> equipmentMap;

    public CsvService(Map<String, Actor> actorMap,
                      Map<String, CrewMember> crewMap,
                      List<Expense> expenseList,
                      Map<String, Equipment> equipmentMap) {
        this.actorMap = actorMap;
        this.crewMap = crewMap;
        this.expenseList = expenseList;
        this.equipmentMap = equipmentMap;
    }

    public int exportActorsToCsv(String filePath) throws IOException {
        ensureParentDir(filePath);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("memberId,name,contactInfo,baseCompensation,characterName,assignedProductionId");
            bw.newLine();
            for (Actor a : actorMap.values()) {
                bw.write(String.join(",",
                        escapeCsv(a.getMemberId()),
                        escapeCsv(a.getName()),
                        escapeCsv(a.getContactInfo()),
                        String.format(Locale.US, "%.2f", a.getBaseCompensation()),
                        escapeCsv(a.getCharacterName()),
                        escapeCsv(a.getAssignedProductionId() != null ? a.getAssignedProductionId() : "")
                ));
                bw.newLine();
            }
        }
        return actorMap.size();
    }

    public int exportCrewToCsv(String filePath) throws IOException {
        ensureParentDir(filePath);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("memberId,roleType,name,contactInfo,baseCompensation,department,experienceYears");
            bw.newLine();
            for (CrewMember c : crewMap.values()) {
                bw.write(String.join(",",
                        escapeCsv(c.getMemberId()),
                        escapeCsv(c.getClass().getSimpleName()),
                        escapeCsv(c.getName()),
                        escapeCsv(c.getContactInfo()),
                        String.format(Locale.US, "%.2f", c.getBaseCompensation()),
                        escapeCsv(c.getDepartment()),
                        String.valueOf(c.getExperienceYears())
                ));
                bw.newLine();
            }
        }
        return crewMap.size();
    }

    public int exportExpensesToCsv(String filePath) throws IOException {
        ensureParentDir(filePath);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("expenseId,productionId,category,description,amount,expenseDate");
            bw.newLine();
            for (Expense e : expenseList) {
                bw.write(String.join(",",
                        escapeCsv(e.getExpenseId()),
                        escapeCsv(e.getProductionId()),
                        escapeCsv(e.getCategory()),
                        escapeCsv(e.getDescription()),
                        String.format(Locale.US, "%.2f", e.getAmount()),
                        escapeCsv(e.getExpenseDate().toString())
                ));
                bw.newLine();
            }
        }
        return expenseList.size();
    }

    public ImportResult importActorsFromCsv(String filePath) throws IOException {
        ImportResult result = new ImportResult();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && trimmed.toLowerCase().startsWith("memberid,")) {
                    continue;
                }
                List<String> cols = parseCsvLine(trimmed);
                if (cols.size() < 5) {
                    result.addError("Line " + lineNum + ": Expected at least 5 columns (found " + cols.size() + ").");
                    continue;
                }
                String id = cols.get(0).trim();
                String name = cols.get(1).trim();
                String contact = cols.get(2).trim();
                String compStr = cols.get(3).trim();
                String character = cols.get(4).trim();
                String prodId = (cols.size() >= 6 && !cols.get(5).trim().isEmpty()) ? cols.get(5).trim() : null;

                if (id.isEmpty() || name.isEmpty() || character.isEmpty()) {
                    result.addError("Line " + lineNum + ": Missing required field (ID, Name, or Character).");
                    continue;
                }
                if (actorMap.containsKey(id)) {
                    result.addError("Line " + lineNum + ": Duplicate Actor ID '" + id + "' skipped.");
                    continue;
                }
                double comp;
                try {
                    comp = Double.parseDouble(compStr);
                    if (comp < 0) {
                        result.addError("Line " + lineNum + ": Negative compensation (" + comp + ") is invalid.");
                        continue;
                    }
                } catch (NumberFormatException ex) {
                    result.addError("Line " + lineNum + ": Invalid numeric compensation '" + compStr + "'.");
                    continue;
                }

                actorMap.put(id, new Actor(id, name, contact.isEmpty() ? "N/A" : contact, comp, character, prodId));
                result.incrementImported();
            }
        }
        return result;
    }

    public ImportResult importEquipmentFromCsv(String filePath) throws IOException {
        ImportResult result = new ImportResult();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && trimmed.toLowerCase().startsWith("equipmentid,")) {
                    continue;
                }
                List<String> cols = parseCsvLine(trimmed);
                if (cols.size() < 4) {
                    result.addError("Line " + lineNum + ": Expected at least 4 columns (found " + cols.size() + ").");
                    continue;
                }
                String id = cols.get(0).trim();
                String name = cols.get(1).trim();
                String category = cols.get(2).trim();
                String rateStr = cols.get(3).trim();

                if (id.isEmpty() || name.isEmpty() || category.isEmpty()) {
                    result.addError("Line " + lineNum + ": Missing required field (ID, Name, or Category).");
                    continue;
                }
                if (equipmentMap.containsKey(id)) {
                    result.addError("Line " + lineNum + ": Duplicate Equipment ID '" + id + "' skipped.");
                    continue;
                }
                double rate;
                try {
                    rate = Double.parseDouble(rateStr);
                    if (rate < 0) {
                        result.addError("Line " + lineNum + ": Negative daily rate (" + rate + ") is invalid.");
                        continue;
                    }
                } catch (NumberFormatException ex) {
                    result.addError("Line " + lineNum + ": Invalid numeric daily rate '" + rateStr + "'.");
                    continue;
                }

                Equipment eq = new Equipment(id, name, category, rate);
                if (cols.size() >= 5 && !cols.get(4).trim().isEmpty()) {
                    try {
                        eq.setCondition(EquipmentCondition.valueOf(cols.get(4).trim().toUpperCase()));
                    } catch (IllegalArgumentException ex) {
                        result.addError("Line " + lineNum + ": Invalid condition '" + cols.get(4).trim() + "' (row skipped).");
                        continue;
                    }
                }
                equipmentMap.put(id, eq);
                result.incrementImported();
            }
        }
        return result;
    }

    private void ensureParentDir(String filePath) {
        File f = new File(filePath);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private List<String> parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        tokens.add(current.toString());
        return tokens;
    }

    public static class ImportResult {
        private int importedCount = 0;
        private final List<String> errors = new ArrayList<>();

        public void incrementImported() {
            importedCount++;
        }

        public void addError(String error) {
            errors.add(error);
        }

        public int getImportedCount() {
            return importedCount;
        }

        public int getSkippedCount() {
            return errors.size();
        }

        public List<String> getErrors() {
            return errors;
        }
    }
}
