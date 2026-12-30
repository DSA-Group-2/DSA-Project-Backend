package edu.upc.dsa;

import edu.upc.dsa.domain.models.Product;
import edu.upc.dsa.domain.repository.Products.ProductManager;
import edu.upc.dsa.domain.repository.Products.ProductManagerImpl;
import edu.upc.dsa.util.ProductDAO;
import io.swagger.jaxrs.config.BeanConfig;
import io.swagger.jersey.listing.ApiListingResourceJSON;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.http.server.StaticHttpHandler;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;

import org.apache.log4j.Logger;

/**
 * Main class.
 *
 */



public class Main {
    // Base URI the Grizzly HTTP server will listen on
    //LOCAL HOST
    public static final String BASE_URI = "http://localhost:8080/dsaApp/";

    //MÁQUINA VIRTUAL
    //public static final String BASE_URI = "http://192.168.10.133:8080/dsaApp/";
    public static final String DB_HOST = "localhost"; 
    final static Logger logger = Logger.getLogger(Main.class);

    /**
     * Starts Grizzly HTTP server exposing JAX-RS resources defined in this application.
     * @return Grizzly HTTP server.
     */
    public static HttpServer startServer() {
        // create a resource config that scans for JAX-RS resources and providers
        // in edu.upc.dsa package
        final ResourceConfig rc = new ResourceConfig().packages("edu.upc.dsa.services");

        rc.register(io.swagger.jaxrs.listing.ApiListingResource.class);
        rc.register(io.swagger.jaxrs.listing.SwaggerSerializers.class);
        rc.register(com.fasterxml.jackson.jaxrs.json.JacksonJaxbJsonProvider.class);
        BeanConfig beanConfig = new BeanConfig();

        beanConfig.setHost("localhost:8080");
        beanConfig.setBasePath("/dsaApp");
        beanConfig.setContact("support@example.com");
        beanConfig.setDescription("REST API for Tracks Manager");
        beanConfig.setLicenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html");
        beanConfig.setResourcePackage("edu.upc.dsa.services");
        beanConfig.setTermsOfServiceUrl("http://www.example.com/resources/eula");
        beanConfig.setTitle("REST API");
        beanConfig.setVersion("1.0.0");
        beanConfig.setScan(true);

        // create and start a new instance of grizzly http server
        // exposing the Jersey application at BASE_URI
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void loadInitialData() {

        ProductManager pm = ProductManagerImpl.getInstance();
        try {
            if (ProductDAO.contar() == 0) {
                ProductDAO.insert("C1", "Espada", 2, "img/Espada.png");
                ProductDAO.insert("C2", "Cargador de pistola", 2.5, "img/CargadordePistola.png");
                ProductDAO.insert("B1", "Botiquin", 3, "img/Botiquin.png");
                ProductDAO.insert("B2", "Granada", 3.5, "img/Granada.png");
                ProductDAO.insert("B3", "Granada de humo", 3.5, "img/GranadadeHumo.png");
                ProductDAO.insert("D1", "Mejora de linterna", 3, "img/Linterna.png");
                ProductDAO.insert("D2", "Pistola láser", 3.5, "img/Pistola.png");
                ProductDAO.insert("D3", "Gafas de visión nocturna", 3.5, "img/GafasdeVisionNocturna.png");

            }
            for (Product p : ProductDAO.todos()) {
                pm.addProduct(p.getId(), p.getName(), p.getPrice(), p.getImage_url());
                pm.getProduct(p.getId()).setSales(p.getSales());
            }
        } catch (SQLException e) {
            e.printStackTrace();


            //pm.addProduct("CF1", "Cafe", 2);
            //pm.addProduct("CF2", "Tallat", 2.25);
            /*
            pm.addUser("NIF1", "El Chaval", "de la Peca", "chaval.peca@gmail.com", null, 500);
            pm.addUser("NIF2", "Manolo", "Vinilo", "manolo.vinilo@gmail.com", "123", 300);
            pm.addUser("NIF3", "Paco", "Synth", "paco.synth@gmail.com", null, 60);
            pm.addUser("NIF4", "Rafa", "Theremín", "rafa.theremin@gmail.com", null, 40);
            pm.addUser("NIF5", "Lola", "Neón", "lola.neon@gmail.com", null, 100);
            pm.addUser("NIF6", "Toni", "Cassette", "toni.cassette@gmail.com", null, 220);
            pm.addUser("NIF7", "Juanjo", "Kazoo", "juanjo.kazoo@gmail.com", null, 140);
            pm.addUser("NIF8", "Santi", "Prog", "santi.prog@gmail.com", null, 330);
            pm.addUser("NIF9", "Marta", "Moog", "marta.moog@gmail.com", null, 55);
            pm.addUser("NIF10", "Carlos", "Distorsión", "carlos.distorsion@gmail.com", null, 85);
            pm.addUser("NIF11", "Nuria", "Vinilo", "nuria.vinilo@gmail.com", null, 90);
            pm.addUser("NIF12", "Óscar", "Synthwave", "oscar.synthwave@gmail.com", null, 80);
            pm.addUser("NIF13", "David", "Frikipop", "david.frikipop@gmail.com", null, 440);
            pm.addUser("NIF14", "Miguel", "Guitarra", "miguel.guitarra@gmail.com", null, 105);
            pm.addUser("NIF15", "Ferran", "Rockabilly", "ferran.rockabilly@gmail.com", null, 170);
             */
        }
    }

    /**
     * Main method.
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        //loadInitialData();
        final HttpServer server = startServer();

        StaticHttpHandler staticHttpHandler = new StaticHttpHandler("./public/");
        server.getServerConfiguration().addHttpHandler(staticHttpHandler, "/");


        logger.info(String.format("Jersey app started with WADL available at "
                + "%sapplication.wadl\nHit enter to stop it...", BASE_URI));

        System.in.read();
        server.stop();
    }
}

