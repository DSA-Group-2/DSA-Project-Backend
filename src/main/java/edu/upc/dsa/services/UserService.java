package edu.upc.dsa.services;


import edu.upc.dsa.domain.models.Credentials;
import edu.upc.dsa.domain.models.Order;
import edu.upc.dsa.domain.models.Product;
import edu.upc.dsa.domain.models.User;
import edu.upc.dsa.domain.repository.Products.ProductManager;
import edu.upc.dsa.domain.repository.Products.ProductManagerImpl;
import edu.upc.dsa.exceptions.EmptyQueueException;
import edu.upc.dsa.exceptions.UserNotFoundException;
import edu.upc.dsa.util.RandomUtils;
import edu.upc.dsa.util.UserDAO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;


@Api(value = "/user", description = "Endpoint to User Service")
@Path("/user")

public class UserService {

    private ProductManager pm;

    public UserService()
    {
        this.pm = ProductManagerImpl.getInstance();

    }

    //LOGIN
    @POST
    @ApiOperation(value = "login", notes = "Comprobar usuario y contraseña")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Login correcto"),
            @ApiResponse(code = 401, message = "Credenciales incorrectas")
    })
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Credentials cr) {
        if (cr == null || cr.getUsername() == null || cr.getPassword() == null)
            return Response.status(400).build();
        try {
            User u = UserDAO.find(cr.getUsername(), cr.getPassword());
            if (u == null) return Response.status(401).build();
            cargar(u.getUsername());
            HashMap<String, String> datos = new HashMap<>();
            datos.put("username", u.getUsername());
            return Response.status(200).entity(datos).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }

    //REGISTER
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addUser(User user) {
        if (user == null || user.getUsername() == null || user.getEmail() == null || user.getPassword() == null)
            return Response.status(400).build();
        try {
            UserDAO.insert(user);                  // guarda en MariaDB
            return Response.status(201).build();   // creado
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            return Response.status(409).build();   // username repetido (UNIQUE)
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }

    @GET
    @ApiOperation(value = "get all Users", notes = "Retorna todos los usuarios")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Product.class, responseContainer="List"),
    })
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)

    public Response getProducts() {
        try {
            HashMap<String, User> users = UserDAO.todos();   // antes: this.pm.findAllUsers() (solo memoria)
            GenericEntity<HashMap<String, User>> entity = new GenericEntity<HashMap<String, User>>(users) {};
            return Response.status(201).entity(entity).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }

    @GET
    @ApiOperation(value = "get a User", notes = "Devuelve un usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Product.class),
            @ApiResponse(code = 404, message = "Producto not found")
    })
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUser(@PathParam("username") String username) {
        try {
            User u = cargar(username);
            if (u == null) return Response.status(404).build(); // no existe
            return Response.status(201).entity(u).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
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
    @ApiOperation(value = "delete a User", notes = "Eliminar un usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful"),
            @ApiResponse(code = 404, message = "Producto not found")
    })
    @Path("/{nif}")
    public Response deleteUser(@PathParam("nif") String nif) {
        try {
            if (!UserDAO.delete(nif)) return Response.status(404).build();
            this.pm.deleteUser(nif);
            return Response.status(201).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
    }

    @PUT
    @ApiOperation(value = "update a User", notes = "Actualiza usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful"),
            @ApiResponse(code = 404, message = "User not found")
    })
    @Path("/")
    public Response updateUser(User user) {
        if (user == null || user.getUsername() == null) return Response.status(400).build();
        try {
            if (!UserDAO.update(user)) return Response.status(404).build();
            this.pm.updateUser(user);
            return Response.status(201).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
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

        User user;
        try {
            user = cargar(order.getDni());   // en memoria o, si no, de MariaDB
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }

        if (user == null)
            return Response.status(404).build();

        double precioTotal = 0;

        for (String idProduct : order.getProductList().keySet()) {

            Product producto = this.pm.getProduct(idProduct);

            if (producto == null)
                return Response.status(404).build();

            int cantidad = order.getProductList().get(idProduct);

            precioTotal = precioTotal + producto.getPrice() * cantidad;
        }
        if (user.getDinero() < precioTotal) {
            return Response.status(409).build();
        }

        double nuevoDinero = user.getDinero() - precioTotal;
        try {
            UserDAO.guardarCompra(user.getUsername(), nuevoDinero, order.getProductList());
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(500).build();
        }
        user.setDinero(nuevoDinero);
        for (String idProducto : order.getProductList().keySet()) {
            user.addProductoInventario(idProducto, order.getProductList().get(idProducto));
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

    //cargar usuario desde memoria, sino lo busca en la base de datos mariaDB.
    private User cargar(String username) throws SQLException {
        User u = this.pm.getUser(username);
        if (u == null) {
            u = UserDAO.find(username, null);
            if (u != null) {
                this.pm.addUser(u.getUsername(), u.getEmail(), null, u.getDinero());
                u = this.pm.getUser(username);
                u.getInventario().putAll(UserDAO.inventario(username));
            }
        }
        return u;
    }

    @POST
    @ApiOperation(value = "insert or remove item", notes = "Añade o quita un objeto en el inventario del usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Successful", response = Order.class),
            @ApiResponse(code = 500, message = "Error")
    })
    @Path("/{username}/item/{idProducto}/{accion}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response addRemoveProduct(@PathParam("username") String username, @PathParam("idProducto") String idProducto,
                                     @PathParam("accion") String accion)
    {
        int cantidad = 1;
        if (accion.equals("quitar")) cantidad = -1;
        User u = this.pm.getUser(username);
        try
        {
            UserDAO.addRemoveItem(username, idProducto, cantidad);
        }
        catch(SQLException e)
        {
            return Response.status(500).build();
        }
        u.addProductoInventario(idProducto, cantidad);
        return Response.status(201).build();
    }


}
