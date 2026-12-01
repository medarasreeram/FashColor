
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    String contextPath = request.getContextPath();
    String errorMessage = (String) request.getAttribute("errorMessage");
    String email = request.getParameter("email");
%>

<section class="fc-auth-page">

    <div class="fc-auth-container">

        <!-- LEFT: FASHION IMAGE -->
        <div class="fc-auth-image">

            <img
                src="<%= contextPath %>/assets/images/products/WOM-DRS-001.jpg"
                alt="Discover the FashColor fashion collection">

            <div class="fc-auth-image-overlay"></div>

            <div class="fc-auth-image-content">

                <span>FASHCOLOR COLLECTION</span>

                <h2>
                    Style is a way
                    to say who you are.
                </h2>

                <p>
                    Discover your style. Express yourself.
                    Make every moment yours.
                </p>

                <div class="fc-auth-image-line"></div>

                <span class="fc-auth-image-caption">
                    DRESS YOUR WAY. EVERY DAY.
                </span>

            </div>

        </div>


        <!-- RIGHT: LOGIN FORM -->
        <div class="fc-auth-form-panel">

            <div class="fc-auth-form-inner">

                <a href="<%= contextPath %>/home" class="fc-auth-brand">
                    Fash<span>Color</span>
                </a>

                <div class="fc-auth-heading">

                    <span class="fc-auth-eyebrow">
                        WELCOME BACK
                    </span>

                    <h1>Sign in to your account.</h1>

                    <p>
                        Your next favourite look is just a step away.
                    </p>

                </div>


                <!-- SUCCESS MESSAGES -->
                <% if ("true".equals(request.getParameter("registered"))) { %>

                    <div class="fc-auth-message fc-auth-success" role="status">
                        <i class="fa-solid fa-circle-check"></i>
                        Registration successful! Please log in.
                    </div>

                <% } %>


                <% if ("true".equals(request.getParameter("logout"))) { %>

                    <div class="fc-auth-message fc-auth-success" role="status">
                        <i class="fa-solid fa-circle-check"></i>
                        You have been logged out successfully.
                    </div>

                <% } %>


                <!-- ERROR MESSAGE -->
                <% if (errorMessage != null) { %>

                    <div class="fc-auth-message fc-auth-error" role="alert">
                        <i class="fa-solid fa-circle-exclamation"></i>
                        <%= errorMessage %>
                    </div>

                <% } %>


                <!-- LOGIN FORM -->
                <form action="<%= contextPath %>/login"
                      method="post"
                      class="fc-login-form">

                    <div class="fc-auth-field">

                        <label for="email">Email Address</label>

                        <div class="fc-auth-input-wrapper">

                            <i class="fa-regular fa-envelope"></i>

                            <input
                                type="email"
                                id="email"
                                name="email"
                                placeholder="Enter your email address"
                                value="<%= email != null ? email : "" %>"
                                autocomplete="email"
                                required>

                        </div>

                    </div>


                    <div class="fc-auth-field">

                        <label for="password">Password</label>

                        <div class="fc-auth-input-wrapper">

                            <i class="fa-solid fa-lock"></i>

                            <input
                                type="password"
                                id="password"
                                name="password"
                                placeholder="Enter your password"
                                autocomplete="current-password"
                                required>

                            <button
                                type="button"
                                class="fc-password-toggle"
                                aria-label="Show password"
                                aria-pressed="false">

                                <i class="fa-regular fa-eye"></i>

                            </button>

                        </div>

                    </div>


                    <button type="submit" class="fc-auth-submit">

                        <span>Sign In</span>

                        <i class="fa-solid fa-arrow-right"></i>

                    </button>

                </form>


                <div class="fc-auth-divider">
                    <span></span>
                    <p>NEW TO FASHCOLOR?</p>
                    <span></span>
                </div>


                <p class="fc-auth-register">
                    Don't have an account?

                    <a href="<%= contextPath %>/register">
                        Create Account
                        <i class="fa-solid fa-arrow-right"></i>
                    </a>
                </p>


                <p class="fc-auth-bottom-text">
                    YOUR STYLE. YOUR STORY.
                </p>

            </div>

        </div>

    </div>

</section>


<!-- PASSWORD VISIBILITY -->
<script>
document.addEventListener("DOMContentLoaded", function () {

    const toggleButton = document.querySelector(".fc-password-toggle");
    const passwordInput = document.getElementById("password");

    if (toggleButton && passwordInput) {

        toggleButton.addEventListener("click", function () {

            const isPassword = passwordInput.type === "password";

            passwordInput.type = isPassword ? "text" : "password";

            toggleButton.innerHTML = isPassword
                ? '<i class="fa-regular fa-eye-slash"></i>'
                : '<i class="fa-regular fa-eye"></i>';

            toggleButton.setAttribute("aria-label",
                isPassword ? "Hide password" : "Show password");

            toggleButton.setAttribute("aria-pressed", String(isPassword));

        });

    }

});
</script>
