import dao.DepositDAO;
import dto.Deposit;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.FileReader;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Import {

    private static final int BATCH_SIZE = 1000;

    public static void main(String[] args) {

        if (args.length < 1) {
            System.err.println("Usage: java Import <fichier.csv>");
            return;
        }

        String csvFile = args[0];
        String line;
        String separator = ",";

        DepositDAO depositDAO = new DepositDAO();
        List<Deposit> depositBatch = new ArrayList<>(BATCH_SIZE);
        int totalCount = 0;
        int lineNum = 1;

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {

            br.readLine();

            while ((line = br.readLine()) != null) {
                lineNum++;
                String[] parts = line.split(separator, -1);

                if (parts.length < 4) {
                    System.err.println("Ligne " + lineNum + " ignorée (format invalide) : " + line);
                    continue;
                }

                try {
                    int userId = Integer.parseInt(parts[0].trim());
                    int pointId = Integer.parseInt(parts[1].trim());
                    int wasteTypeId = Integer.parseInt(parts[2].trim());
                    double poids = Double.parseDouble(parts[3].trim());

                    Deposit deposit = new Deposit();
                    deposit.setUserId(userId);
                    deposit.setPointId(pointId);
                    deposit.setWasteTypeId(wasteTypeId);
                    deposit.setPoids(poids);
                    deposit.setDateDepot(new Date());
                    deposit.setCollecte(false);

                    depositBatch.add(deposit);

                    if (depositBatch.size() >= BATCH_SIZE) {
                        System.out.println("Inserting batch of " + depositBatch.size() + " deposits...");
                        depositDAO.createBatch(depositBatch);
                        totalCount += depositBatch.size();
                        depositBatch.clear();
                    }

                } catch (NumberFormatException e) {
                    System.err.println("Erreur de format de nombre sur la ligne " + lineNum + " : " + line);
                }
            }

            if (!depositBatch.isEmpty()) {
                System.out.println("Inserting final batch of " + depositBatch.size() + " deposits...");
                depositDAO.createBatch(depositBatch);
                totalCount += depositBatch.size();
            }

            System.out.println("Import terminé, " + totalCount + " dépôts ajoutés.");

        } catch (FileNotFoundException e) {
            System.err.println("Erreur : le fichier '" + csvFile + "' n'a pas été trouvé.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du fichier CSV.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Erreur de base de données lors de l'insertion en batch. Le traitement est arrêté. Ligne approx: " + lineNum);
            e.printStackTrace();
        }
    }
}
