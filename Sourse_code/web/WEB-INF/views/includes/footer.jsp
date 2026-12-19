<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% String footerCtx = request.getContextPath(); %>
<footer class="site-footer">
    <div class="container">
        <div class="footer-grid">
            <div>
                <a class="footer-logo-wrap" href="<%= footerCtx %>/home">
                    <img class="footer-logo" src="<%= footerCtx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
                </a>
                <p>Connecting local Ethiopian farmers directly with restaurants, retailers, and households through transparent harvest pre-orders.</p>
            </div>
            <div>
                <h4>Platform</h4>
                <a href="<%= footerCtx %>/home">Home</a>
                <a href="<%= footerCtx %>/products">Browse Produce</a>
                <a href="<%= footerCtx %>/register/buyer">Buyer Registration</a>
                <a href="<%= footerCtx %>/register/farmer">Farmer Registration</a>
            </div>
            <div>
                <h4>Account</h4>
                <a href="<%= footerCtx %>/login">Sign In</a>
                <a href="<%= footerCtx %>/home#how-it-works">How Pre-Orders Work</a>
                <a href="<%= footerCtx %>/home#benefits">Benefits</a>
            </div>
        </div>
        <div class="footer-bottom">
            <span>&copy; 2026 Geberehub &mdash; Local Farm-to-Table Supply Chain &amp; Pre-Order Hub</span>
            <span>Java Servlets &bull; JSP &bull; JDBC &bull; SQLite &bull; Apache Tomcat 10.1</span>
        </div>
    </div>
</footer>
<script src="<%= footerCtx %>/assets/js/app.js"></script>
