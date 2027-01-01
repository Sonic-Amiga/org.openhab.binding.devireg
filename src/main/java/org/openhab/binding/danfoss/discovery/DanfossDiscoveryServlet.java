package org.openhab.binding.danfoss.discovery;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;

import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.danfoss.internal.DanfossBindingConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.servlet.whiteboard.HttpWhiteboardConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component(immediate = true, service = Servlet.class, property = {
        HttpWhiteboardConstants.HTTP_WHITEBOARD_SERVLET_PATTERN + "=/" + DanfossBindingConstants.BINDING_ID + "/*",
        HttpWhiteboardConstants.HTTP_WHITEBOARD_SERVLET_NAME + "=" + DanfossBindingConstants.BINDING_ID
                + "-discovery" })
public class DanfossDiscoveryServlet extends HttpServlet {

    private static final long serialVersionUID = 4277870755120852304L;
    private final Logger logger = LoggerFactory.getLogger(DanfossDiscoveryServlet.class);
    private static final String RESOURCE_URL = "/" + DanfossBindingConstants.BINDING_ID;

    @Override
    protected void doGet(@Nullable HttpServletRequest req, @Nullable HttpServletResponse resp)
            throws ServletException, IOException {

        if (req == null || resp == null) {
            return;
        }

        String uri = req.getRequestURI();

        if (uri == null) {
            // This doesn't make any sense but Eclipse simply forced me to write this
            logger.debug("GET: null URI");
            resp.sendRedirect(RESOURCE_URL + "/");
            return;
        }

        String filePath = uri.substring(RESOURCE_URL.length());
        logger.trace("GET {}", filePath);

        if (filePath.isEmpty()) {
            resp.sendRedirect(RESOURCE_URL + "/");
            return;
        } else if (filePath.equals("/")) {
            filePath = "/configreceiver.html";
        }

        InputStream in = getClass().getResourceAsStream("/ui" + filePath);

        if (in != null) {
            String type;

            // guessContentTypeFromName() doesn't know .js
            if (filePath.endsWith(".js")) {
                type = "application/javascript";
            } else {
                type = URLConnection.guessContentTypeFromName(filePath);
            }

            logger.trace("content-type {}", type);

            resp.addHeader("content-type", type);
            in.transferTo(resp.getOutputStream());
        } else {
            resp.sendError(404, "Not found");
        }
    }
}
