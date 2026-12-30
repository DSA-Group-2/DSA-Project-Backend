package edu.upc.dsa;

import edu.upc.dsa.db.DBUtils;
import edu.upc.dsa.domain.models.Credentials;
import edu.upc.dsa.domain.models.Order;
import edu.upc.dsa.domain.models.Product;
import edu.upc.dsa.domain.models.User;
import edu.upc.dsa.domain.repository.Products.ProductManager;
import edu.upc.dsa.domain.repository.Products.ProductManagerImpl;
import edu.upc.dsa.services.UserService;
import edu.upc.dsa.util.ProductDAO;
import edu.upc.dsa.util.UserDAO;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

import javax.ws.rs.core.Response;
import java.sql.Connection;
import java.util.UUID;

/** Integration tests that require the configured MariaDB database to be available. */
public class UserPurchaseIntegrationTest {
    private final String username = "test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    private final String productId = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    private final String password = "integration-test-password";
    private final ProductManager productManager = ProductManagerImpl.getInstance();
    private boolean userCreated;
    private boolean productCreated;

    @Test
    public void opensDatabaseConnection() throws Exception {
        try (Connection connection = DBUtils.getConnection()) {
            Assert.assertNotNull("DBUtils should return a database connection", connection);
            Assert.assertFalse("Database connection should be open", connection.isClosed());
        }
    }

    @Test
    public void registersLogsInAddsMoneyAndBuysProducts() throws Exception {
        UserService service = new UserService();
        Product product = new Product(productId, "Integration test item", 7.0, "test.png");

        Response registration = service.addUser(new User(username, username + "@example.test", password, 0));
        try {
            userCreated = registration.getStatus() == 201;
            Assert.assertEquals(201, registration.getStatus());
        } finally {
            registration.close();
        }

        ProductDAO.insert(productId, product.getName(), product.getPrice(), product.getImage_url());
        productCreated = true;
        productManager.addProduct(productId, product.getName(), product.getPrice(), product.getImage_url());

        Response credit = service.updateUser(new User(username, username + "@example.test", null, 100));
        try {
            Assert.assertEquals("Updating the user's balance should succeed", 201, credit.getStatus());
        } finally {
            credit.close();
        }

        Credentials credentials = new Credentials();
        credentials.setUsername(username);
        credentials.setPassword(password);
        Response login = service.login(credentials);
        try {
            Assert.assertEquals("Registered credentials should log in", 200, login.getStatus());
        } finally {
            login.close();
        }

        Order order = new Order(username);
        order.addLP(2, productId);
        Response purchase = service.makeOrder(order);
        try {
            Assert.assertEquals("User should be able to buy the product with the credited balance",
                    201, purchase.getStatus());
        } finally {
            purchase.close();
        }

        Assert.assertEquals(86.0, UserDAO.find(username, null).getDinero(), 0.001);
        Assert.assertEquals(Integer.valueOf(2), UserDAO.inventario(username).get(productId));
        Assert.assertEquals(2, findProduct(productId).getSales());
    }

    @After
    public void cleanUp() throws Exception {
        if (userCreated) {
            UserDAO.delete(username);
            productManager.deleteUser(username);
        }
        if (productCreated) {
            ProductDAO.delete(productId);
            productManager.deleteProduct(productId);
        }
    }

    private Product findProduct(String id) throws Exception {
        for (Product product : ProductDAO.todos()) {
            if (id.equals(product.getId())) return product;
        }
        throw new AssertionError("Product was not returned by the ORM: " + id);
    }
}
