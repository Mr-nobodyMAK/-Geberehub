<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String errAttr = (String) request.getAttribute("error");
    String errParam = request.getParameter("error");
    String okAttr = (String) request.getAttribute("success");

    if (errAttr != null && !errAttr.isEmpty()) { %>
        <div class="alert alert-error"><%= HtmlUtil.escape(errAttr) %></div>
<%  } else if (errParam != null && !errParam.isEmpty()) {
        String msg = errParam;
        if ("auth".equals(errParam)) msg = "Please sign in to access that page.";
        else if ("suspended".equals(errParam)) msg = "Your account has been suspended. Please contact an administrator.";
%>
        <div class="alert alert-error"><%= HtmlUtil.escape(msg) %></div>
<%  }
    if (okAttr != null && !okAttr.isEmpty()) { %>
        <div class="alert alert-success"><%= HtmlUtil.escape(okAttr) %></div>
<%  }
    if ("1".equals(request.getParameter("saved"))) { %>
        <div class="alert alert-success">Saved successfully.</div>
<%  } else if (request.getParameter("updated") != null) { %>
        <div class="alert alert-success">Updated successfully.</div>
<%  } else if ("1".equals(request.getParameter("deleted"))) { %>
        <div class="alert alert-success">Removed successfully.</div>
<%  } else if ("1".equals(request.getParameter("deactivated"))) { %>
        <div class="alert alert-info">This product has existing order history, so it was marked INACTIVE instead of being deleted.</div>
<%  } else if (request.getParameter("placed") != null) { %>
        <div class="alert alert-success">Pre-order #<%= HtmlUtil.escape(request.getParameter("placed")) %> placed successfully! Track its progress below.</div>
<%  } else if (request.getParameter("cancelled") != null) { %>
        <div class="alert alert-info">Order #<%= HtmlUtil.escape(request.getParameter("cancelled")) %> has been cancelled and stock restored.</div>
<%  } else if (request.getParameter("verified") != null) { %>
        <div class="alert alert-success">Farmer verification updated to <%= HtmlUtil.escape(request.getParameter("verified")) %>.</div>
<%  } else if (request.getParameter("paymentUpdated") != null) { %>
        <div class="alert alert-success">Payment status updated for order #<%= HtmlUtil.escape(request.getParameter("paymentUpdated")) %>.</div>
<%  } %>
