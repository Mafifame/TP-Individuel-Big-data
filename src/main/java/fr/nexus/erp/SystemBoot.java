package fr.nexus.erp;

public class SystemBoot {

    public static boolean checkAccess(int niveau){

        if(niveau < 5 ){
            System.out.println("Accès bloqué !");
        }else{
            System.out.println("Bienvenue à Nexus !");
        }
        return true;
    }

    public static void etapeProgramme(){
        String[] LesEtapes = {
                "Initialisation",
                "Connexion DB",
                "Nettoyage",
                "Export"
        };

        for(String etape : LesEtapes){
            System.out.println("Etape du programe :" + etape);
        }
    }

}
