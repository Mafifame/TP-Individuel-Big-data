package fr.nexus.erp;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;

import java.util.Properties;

public class DataEngine {

    public static void runPipeline(){

        //Configuration spark
        System.setProperty("hadoop.home.dir", "C:\\Hadoop\\hadoop-3.3.6");
        System.load("C:\\Hadoop\\hadoop-3.3.6\\bin\\hadoop.dll");
        SparkSession spark = SparkSession.builder()
                .appName("Nexus erp")
                .config("spark.master", "local[*]")
                .getOrCreate();

        //Connexion à la base
        String url = "jdbc:mysql://localhost:3306/nexus_erp";
        String user = "root";
        String password = "";

        Properties connectionProp = new Properties();
        connectionProp.put("user", user);
        connectionProp.put("password", password);
        connectionProp.put("driver", "com.mysql.cj.jdbc.Driver");

        System.out.println("===========================================");
        System.out.println("CONNEXION DB MYSQL ");
        System.out.println("===========================================");

        Dataset<Row> dfMySQL = spark.read().jdbc(url, "server_logs", connectionProp);

        Dataset<Row> dfTransform = dfMySQL.select("nom_serveur", "region_serveur", "statut_serveur");
        dfTransform.show(3);

        System.out.println("===========================================");
        System.out.println("Etape MAP");
        System.out.println("===========================================");

        Dataset<Row> dfMap = dfMySQL
                .select("nom_serveur", "region_serveur", "statut_serveur")
                .select(dfMySQL.col("region_serveur").isNotNull());
        dfMap.show(8);


        System.out.println("===========================================");
        System.out.println("Etape Reduce et Shuffle");
        System.out.println("===========================================");

        Dataset<Row> dfReduce = dfMap.orderBy("region_serveur", "statut_serveur");
        dfReduce.show(8);

        System.out.println("===========================================");
        System.out.println("Exportation de la data");
        System.out.println("===========================================");

        String archives_logs_serveurs = "export_server_logs_by_region_serveur_json";

        dfReduce.write()
                .mode(SaveMode.Overwrite)
                .partitionBy("region_serveur")
                .json(archives_logs_serveurs);

        System.out.println("Export réalisé: " + archives_logs_serveurs);

        spark.stop();

    }

}
