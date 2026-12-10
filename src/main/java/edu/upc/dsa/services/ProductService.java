package edu.upc.dsa.services;


import edu.upc.dsa.domain.models.Product;
import edu.upc.dsa.domain.models.Order;
import edu.upc.dsa.domain.models.User;
import edu.upc.dsa.util.ProductDAO;


import edu.upc.dsa.domain.repository.Products.ProductManager;
import edu.upc.dsa.domain.repository.Products.ProductManagerImpl;


import edu.upc.dsa.exceptions.EmptyQueueException;
import edu.upc.dsa.exceptions.UserNotFoundException;
import edu.upc.dsa.util.DBUtils;
import edu.upc.dsa.util.RandomUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.*;
import java.util.List;

@Api(value = "/product", description = "Endpoint to Product Service")
@Path("/product")

public class ProductService {

    private ProductManager pm;

    public ProductService()
    {
        this.pm = ProductManagerImpl.getInstance();

    }

    @GET
    @ApiOperation(value = "get all Product", notes = "Retorna todos los productos")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Product.class, responseContainer="List"),
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)

    public Response getProducts() {

        List<Product> products = this.pm.findAllProducts();

        GenericEntity<List<Product>> entity = new GenericEntity<List<Product>>(products) {};
        return Response.status(201).entity(entity).build()  ;

    }

    @GET
    @ApiOperation(value = "get a Product", notes = "Devuelve un producto")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Product.class),
            @ApiResponse(code = 404, message = "Producto not found")
    })
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getProduct(@PathParam("id") String id) {
        Product t = this.pm.getProduct(id);
        if (t == null) return Response.status(404).build();
        else  return Response.status(201).entity(t).build();
    }

    @GET
    @ApiOperation(value = "getOrderedProductsbyPrice", notes = "Productos ordenados por precios de forma ascendiente.")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Product.class),
    })

    @Path("/byPrice")
    @Produces(MediaType.APPLICATION_JSON)

    public Response getOrderedProductsbyPrice() {

        List<Product> products = this.pm.getProductsByPriceAscendiente();

        GenericEntity<List<Product>> entity = new GenericEntity<List<Product>>(products) {};
        return Response.status(201).entity(entity).build()  ;
    }

    @GET
    @ApiOperation(value = "getOrderedProductsbySales", notes = "Productos ordenados por ventas de forma descendiente.")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Product.class),
    })

    @Path("/bySales")
    @Produces(MediaType.APPLICATION_JSON)

    public Response getOrderedProductsbySale() {

        List<Product> products = this.pm.getProductsBySalesDescendiente();

        GenericEntity<List<Product>> entity = new GenericEntity<List<Product>>(products) {};
        return Response.status(201).entity(entity).build()  ;
    }

    @GET
    @ApiOperation(value = "get executed orders of a user", notes = "Pedidos ya servidos de un usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Order.class, responseContainer = "List"),
            @ApiResponse(code = 404, message = "User not found")
    })
    @Path("/orders/{nif}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getExecutedOrdersbyUser(@PathParam("nif") String nif) {

        User user = this.pm.getUser(nif);
        if (user == null) return Response.status(404).build();

        List<Order> orders = user.getUserOrders();

        GenericEntity<List<Order>> entity = new GenericEntity<List<Order>>(orders) {};
        return Response.status(201).entity(entity).build();
    }


    @DELETE
    @ApiOperation(value = "delete a Product", notes = "Eliminar un producto")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful"),
            @ApiResponse(code = 404, message = "Producto not found")
    })
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") String id) {
        Product t = this.pm.getProduct(id);
        if (t == null) return Response.status(404).build();
        else {
            try { ProductDAO.delete(id); } catch (SQLException e) { e.printStackTrace(); return Response.status(500).build(); }
            this.pm.deleteProduct(id);
        }
        return Response.status(201).build();
    }

    @PUT
    @ApiOperation(value = "update a Product", notes = "Actualiza producto")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful"),
            @ApiResponse(code = 404, message = "Producto not found")
    })
    @Path("/")
    public Response updateProduct(Product product) {

        Product t = this.pm.updateProduct(product);

        if (t == null) return Response.status(404).build();
        try { ProductDAO.update(product); } catch (SQLException e) { e.printStackTrace(); return Response.status(500).build(); }

        return Response.status(201).build();
    }



    @POST
    @ApiOperation(value = "create a new Product", notes = "Crear nuevo Producto")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response=Product.class),
            @ApiResponse(code = 500, message = "Validation Error")

    })

    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response newProduct(Product product) {

        //if (product.getId()==null || product.getName()==null || product.getPrice()==0.0)

        if (product.getName()==null || product.getPrice()==0.0)

        {
            return Response.status(500).entity(product).build();
        }

        if (product.getId() == null || product.getId().trim().isEmpty())
        {
            product.setId(RandomUtils.getId());
        }


        if (this.pm.getProduct(product.getId()) != null)
        {
            return Response.status(500).entity(product).build();
        }
        try {
            ProductDAO.insert(product.getId(), product.getName(), product.getPrice(), product.getImage_url());
        }
        catch (SQLException e)
        {
            e.printStackTrace(); return Response.status(500).build();
        }
        this.pm.addProduct(product.getId(), product.getName(), product.getPrice(), product.getImage_url());
        return Response.status(201).entity(product).build();
    }


    @POST
    @ApiOperation(value = "make an order", notes = "Un usuario identificado realiza un pedido")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Order.class),
            @ApiResponse(code = 404, message = "User or product not found"),
            @ApiResponse(code = 500, message = "Validation Error")
    })
    @Path("/order")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response makeOrder(Order order) {

        if (order == null || order.getDni() == null
                || order.getProductList() == null || order.getProductList().isEmpty())
            return Response.status(500).build();

        for (Integer cantidad : order.getProductList().values())
        {
            if (cantidad == null || cantidad <= 0)
                return Response.status(500).build();
        }

        if (this.pm.getUser(order.getDni()) == null)
            return Response.status(404).build();

        for (String idProduct : order.getProductList().keySet()) {
            if (this.pm.getProduct(idProduct) == null)
                return Response.status(404).build();
        }

        this.pm.addOrder(order);
        return Response.status(201).entity(order).build();
    }

    @POST
    @ApiOperation(value = "serve an order", notes = "Sirve el siguiente pedido de la cola (orden de llegada)")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Order.class),
            @ApiResponse(code = 404, message = "Empty queue or user not found")
    })
    @Path("/order/serve")
    @Produces(MediaType.APPLICATION_JSON)
    public Response serveOrder() {
        try {
            Order order = this.pm.deliverOrder();
            return Response.status(201).entity(order).build();
        } catch (EmptyQueueException e) {
            return Response.status(404).entity(e.getMessage()).build();
        } catch (UserNotFoundException e) {
            return Response.status(404).entity(e.getMessage()).build();
        }
    }


    public static class DB {

        public static void insert() throws SQLException {

            Connection connection = DBUtils.getConnection();
            Statement statement1  = connection.createStatement();
            statement1.execute("INSERT INTO User (ID, lastName, firstName, address, city) VALUES (0,'88888', 'G4', 'G5theAddress', 'G6theCity')");
            // i = x / 0
            connection.close();

    /*
            Connection connection=null;
            try {
                connection = DBUtils.getConnection();


                Statement statement1  = connection.createStatement();
                statement1.execute("INSERT INTO User (ID, lastName, firstName, address, city) VALUES (0,'88888', 'thMceF\'irstName', 'theAddress', 'theCity')");
                //connection.close();

            }
            catch (Exception e) {
               // ...
            }
            finally {
                connection.close();
            }
    */
        }


        private static String getType (int type) {
            String ret = null;
            switch (type) {
                case java.sql.Types.VARCHAR:
                    ret ="VARCHAR";
                    break;
                case java.sql.Types.INTEGER:
                    ret = "INTEGER";
                    break;
                case java.sql.Types.DATE:
                    ret = "DATE";
                    break;

            }

            return ret;
        }


        public static void findAll()  throws Exception {
            Connection connection = null;
            try {
                connection = DBUtils.getConnection();
                Statement statement2 = connection.createStatement();
                ResultSet rs = statement2.executeQuery("SELECT *  FROM User WHERE 1=1");
                // INTROSPECCIÓ BBDD
                ResultSetMetaData rsmd = rs.getMetaData();
                System.out.println("cols "+rsmd.getColumnCount());
                int i = 1;
                while (i<=rsmd.getColumnCount()) {
                    System.out.println("col  "+i+" "+rsmd.getColumnName(i)+" "+
                            rsmd.getColumnType(i)+ " "+ DB.getType(rsmd.getColumnType(i)));
                    i++;
                }

                int id;
                String lasName, address, city;

                while (rs.next()) {
                    id = (Integer) rs.getObject(1); // 0
                    lasName = (String) rs.getObject(2);
                    address = (String) rs.getObject(3);
                    city = (String) rs.getObject(4);
                    System.out.println(id+" "+lasName+" "+address+" "+city);

                    // Per cada propietat dins de la fila:
                    // while (j<=rsmd.getNumColumn()) {
                    // theValue = rs.getObject(j);
                    // theProperty = rsmd.getColumnName(j);
                    // ObjectHelper.setter(theObject, theProperty, theValue);
                    // }
                }
            } catch (Exception e) {
                //log.d ("", e)
                e.printStackTrace();
            } finally {
                connection.close();
            }
        }

        public static void main(String[] args) throws Exception {
            insert();
            findAll();
        }

    }
}