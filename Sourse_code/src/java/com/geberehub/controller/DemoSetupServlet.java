package com.geberehub.controller;

import com.geberehub.util.DemoDataPopulator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;

/**
 * Repeatable development endpoint to populate fictional demo farmers, buyers,
 * products, images, and pre-orders without duplicating existing records.
 */
@WebServlet("/setup-demo")
public class DemoSetupServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain; charset=UTF-8");
        try {
            File assetsDir = DemoDataPopulator.resolveDemoAssetsDir(getServletContext().getRealPath("/demo-assets"));
            DemoDataPopulator.Summary s = DemoDataPopulator.populate(assetsDir);
            response.getWriter().println("Geberehub demo population completed (idempotent).");
            response.getWriter().println("Farmers created : " + s.farmersCreated);
            response.getWriter().println("Buyers created  : " + s.buyersCreated);
            response.getWriter().println("Products created: " + s.productsCreated);
            response.getWriter().println("Images copied   : " + s.imagesAdded);
            response.getWriter().println("Orders created  : " + s.ordersCreated);
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Demo population failed. Check server logs for details.");
        }
    }
}
