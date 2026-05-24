package com.book.book.rest;

import com.book.book.async.LongCalculationBean;
import com.book.book.entity.Book;
import com.book.book.service.BookService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    @Inject
    private BookService bookService;

    @Inject
    private LongCalculationBean asyncBean;

    @GET
    public Response getAll() {
        return Response.ok(bookService.findAll()).build();
    }

    @POST
    public Response create(Book book) {
        bookService.create(book);
        return Response.status(201).entity(book).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        Book book = bookService.findAll().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (book == null) return Response.status(404).build();
        return Response.ok(book).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Book book) {
        return Response.ok(bookService.updateWithRetry(id, book.getTitle(), book.getPrice(), 3)).build();
    }

    @PUT
    @Path("/pricing/{id}")
    public Response applyPricing(@PathParam("id") Long id) {
        return Response.ok(bookService.applyPricingStrategy(id)).build();
    }

    @POST
    @Path("/async")
    public Response triggerAsync() throws InterruptedException {
        Future<String> future = asyncBean.runLongTask();
        return Response.accepted("Async task started. Check server logs in 2 seconds.").build();
    }

    @GET
    @Path("/async-result")
    public Response getAsyncResult() throws InterruptedException, ExecutionException {
        Future<Integer> future = asyncBean.calculatePriceWithDiscount(100.0);
        Integer result = future.get(); // Blocks until done
        return Response.ok("Async calculation result: " + result).build();
    }

    @POST
    @Path("/conflict-demo/{id}")
    public Response conflictDemo(@PathParam("id") Long id) {
        try {
            Book result = bookService.triggerConflictDemo(id);
            return Response.ok("Conflict resolved: " + result).build();
        } catch (Exception e) {
            return Response.status(409).entity("Optimistic lock conflict: " + e.getMessage()).build();
        }
    }
}