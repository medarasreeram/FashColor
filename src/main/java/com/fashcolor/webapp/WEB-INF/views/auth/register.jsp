
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account | FashColor</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/register.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">

    <style>
        .fc-password-wrapper {
            position: relative;
            width: 100%;
        }

        .fc-password-wrapper input {
            width: 100%;
            padding-right: 45px;
        }

        .fc-password-toggle {
            position: absolute;
            top: 50%;
            right: 14px;
            transform: translateY(-50%);
            border: none;
            background: transparent;
            color: #777;
            cursor: pointer;
            font-size: 16px;
            padding: 5px;
        }

        .fc-password-toggle:hover {
            color: #171717;
        }

        .fc-password-wrapper input::-ms-reveal,
        .fc-password-wrapper input::-ms-clear {
            display: none;
        }
    </style>
</head>

<body>

<div class="fc-auth-page">
    <div class="fc-auth-container">

        <div class="fc-auth-image">
            <img
                src="${pageContext.request.contextPath}/assets/images/products/WOM-DRS-001.jpg"
                alt="FashColor Indian fashion collection">

            <div class="fc-auth-image-overlay"></div>

            <div class="fc-auth-image-content">
                <a href="${pageContext.request.contextPath}/home"
                   class="fc-auth-brand">Fash<span>Color</span></a>

                <p class="fc-auth-eyebrow">YOUR STYLE, YOUR STORY</p>

                <h1>Discover a Style That Is Yours.</h1>

                <p>Celebrate every occasion with fashion that reflects you.</p>
            </div>
        </div>

        <div class="fc-auth-form-panel">
            <div class="fc-auth-form-inner">

                <p class="fc-auth-eyebrow">JOIN FASHCOLOR</p>

                <h2 class="fc-auth-heading">Create Account</h2>

                <p class="fc-auth-bottom-text">
                    Create your account and discover your style.
                </p>

                <% if (request.getAttribute("errorMessage") != null) { %>
                    <div class="fc-auth-message fc-auth-error">
                        <%= request.getAttribute("errorMessage") %>
                    </div>
                <% } %>

                <% if (request.getAttribute("successMessage") != null) { %>
                    <div class="fc-auth-message fc-auth-success">
                        <%= request.getAttribute("successMessage") %>
                    </div>
                <% } %>

                <form action="${pageContext.request.contextPath}/register"
                      method="post"
                      class="fc-login-form">

                    <div class="fc-auth-field">
                        <label for="firstName">First Name</label>
                        <input type="text" id="firstName" name="firstName"
                               placeholder="Enter your first name"
                               value="${param.firstName}" required>
                    </div>

                    <div class="fc-auth-field">
                        <label for="lastName">Last Name</label>
                        <input type="text" id="lastName" name="lastName"
                               placeholder="Enter your last name"
                               value="${param.lastName}" required>
                    </div>

                    <div class="fc-auth-field">
                        <label for="email">Email Address</label>
                        <input type="email" id="email" name="email"
                               placeholder="Enter your email address"
                               value="${param.email}" required>
                    </div>

                    <div class="fc-auth-field">
                        <label for="phone">Phone Number</label>
                        <input type="tel" id="phone" name="phone"
                               placeholder="Enter your phone number"
                               value="${param.phone}" required>
                    </div>

                    <div class="fc-auth-field">
                        <label for="password">Password</label>

                        <div class="fc-password-wrapper">
                            <input type="password" id="password"
                                   name="password"
                                   placeholder="Create a password"
                                   autocomplete="new-password" required>

                            <button type="button"
                                    class="fc-password-toggle"
                                    data-target="password"
                                    aria-label="Show password">
                                <i class="fa-regular fa-eye"></i>
                            </button>
                        </div>
                    </div>

                    <div class="fc-auth-field">
                        <label for="confirmPassword">Confirm Password</label>

                        <div class="fc-password-wrapper">
                            <input type="password" id="confirmPassword"
                                   name="confirmPassword"
                                   placeholder="Confirm your password"
                                   autocomplete="new-password" required>

                            <button type="button"
                                    class="fc-password-toggle"
                                    data-target="confirmPassword"
                                    aria-label="Show confirm password">
                                <i class="fa-regular fa-eye"></i>
                            </button>
                        </div>
                    </div>

                    <button type="submit" class="fc-auth-submit">
                        Create Account
                    </button>

                </form>

                <div class="fc-auth-divider"></div>

                <p class="fc-auth-register">
                    Already have an account?

                    <a href="${pageContext.request.contextPath}/login">
                        Sign In
                    </a>
                </p>

            </div>
        </div>

    </div>
</div>

<script>
document.querySelectorAll(".fc-password-toggle").forEach(function(button) {

    button.addEventListener("click", function() {

        const inputId = button.getAttribute("data-target");
        const passwordInput = document.getElementById(inputId);
        const eyeIcon = button.querySelector("i");

        if (passwordInput.type === "password") {
            passwordInput.type = "text";
            eyeIcon.classList.remove("fa-eye");
            eyeIcon.classList.add("fa-eye-slash");
            button.setAttribute("aria-label", "Hide password");
        } else {
            passwordInput.type = "password";
            eyeIcon.classList.remove("fa-eye-slash");
            eyeIcon.classList.add("fa-eye");
            button.setAttribute("aria-label", "Show password");
        }
    });

});
</script>

</body>
</html>
