import dao.DepositDAO;
import dto.Deposit;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;

public class Import {

    public static void main(String[] args) {

        if (args.length < 1) {
            System.out.println("Usage: java Import <fichier.csv>");
            return;
        }

        String csvFile = args[0];
        String line;
        String separator = ",";

        DepositDAO depositDAO = new DepositDAO();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {

            int count = 0;

            // Lecture du header
            line = br.readLine();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(separator);

                if (parts.length < 4) {
                    System.out.println("Ligne ignorée (format invalide) : " + line);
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
                    deposit.setDateDepot(LocalDateTime.now());
                    deposit.setCollecte(false);

                    depositDAO.create(deposit);
                    count++;

                } catch (Exception e) {
                    System.out.println("Erreur lors de l'import de la ligne : " + line);
                    e.printStackTrace();
                }
            }

            System.out.println("Import terminé, " + count + " dépôts ajoutés.");

        } catch (Exception e) {
            System.out.println("Erreur lors de la lecture du fichier CSV.");
            e.printStackTrace();
        }
    }
}