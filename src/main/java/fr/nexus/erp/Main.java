package fr.nexus.erp;

public class Main {

    public static void main(String[] args){

        int accreditation = 6;//Pour tester

        if (!SystemBoot.checkAccess(accreditation)) {

            System.out.println("Accès refusé, arrêt du programme !");

        }
        SystemBoot.etapeProgramme();

        DataEngine.runPipeline();

    }

}
