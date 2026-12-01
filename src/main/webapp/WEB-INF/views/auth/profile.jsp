
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section class="profile-page">
    <div class="profile-container">

        <div class="profile-heading">
            <span class="eyebrow">MY ACCOUNT</span>
            <h1>Welcome to Your Space</h1>
            <p>Manage your personal details and delivery information.</p>
        </div>

        <!-- Address Messages -->
        <c:if test="${not empty successMessage}">
            <div class="profile-message success">
                <i class="fa-solid fa-circle-check"></i>
                <c:out value="${successMessage}" />
            </div>
        </c:if>

        <c:if test="${not empty errorMessage}">
            <div class="profile-message error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <c:out value="${errorMessage}" />
            </div>
        </c:if>

        <!-- Profile Messages -->
        <c:if test="${not empty profileSuccessMessage}">
            <div class="profile-message success">
                <i class="fa-solid fa-circle-check"></i>
                <c:out value="${profileSuccessMessage}" />
            </div>
        </c:if>

        <c:if test="${not empty profileErrorMessage}">
            <div class="profile-message error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <c:out value="${profileErrorMessage}" />
            </div>
        </c:if>

        <!-- Password Messages -->
        <c:if test="${not empty passwordSuccessMessage}">
            <div class="profile-message success">
                <i class="fa-solid fa-circle-check"></i>
                <c:out value="${passwordSuccessMessage}" />
            </div>
        </c:if>

        <c:if test="${not empty passwordErrorMessage}">
            <div class="profile-message error">
                <i class="fa-solid fa-circle-exclamation"></i>
                <c:out value="${passwordErrorMessage}" />
            </div>
        </c:if>

        <div class="profile-grid">

            <!-- Edit Profile -->
            <section class="profile-card">
                <div class="profile-card-heading">
                    <div>
                        <span class="eyebrow">PERSONAL DETAILS</span>
                        <h2>Edit My Profile</h2>
                    </div>
                    <i class="fa-regular fa-user"></i>
                </div>

                <form action="${pageContext.request.contextPath}/profile/update"
                      method="post"
                      class="address-form">

                    <div class="form-group">
                        <label for="firstName">First Name *</label>
                        <input type="text"
                               id="firstName"
                               name="firstName"
                               maxlength="50"
                               value="<c:out value='${user.firstName}' />"
                               placeholder="Enter your first name"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="lastName">Last Name *</label>
                        <input type="text"
                               id="lastName"
                               name="lastName"
                               maxlength="50"
                               value="<c:out value='${user.lastName}' />"
                               placeholder="Enter your last name"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="email">Email Address *</label>
                        <input type="email"
                               id="email"
                               name="email"
                               maxlength="150"
                               value="<c:out value='${user.email}' />"
                               placeholder="Enter your email"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="phone">Phone Number</label>
                        <input type="tel"
                               id="phone"
                               name="phone"
                               maxlength="15"
                               value="<c:out value='${user.phone}' />"
                               placeholder="Enter your phone number">
                    </div>

                    <button type="submit" class="profile-primary-button">
                        <i class="fa-solid fa-floppy-disk"></i>
                        Save Profile
                    </button>
                </form>
            </section>

            <!-- Add Address -->
            <section class="profile-card address-card">
                <div class="profile-card-heading">
                    <div>
                        <span class="eyebrow">DELIVERY INFORMATION</span>
                        <h2>Add New Address</h2>
                    </div>
                    <i class="fa-solid fa-location-dot"></i>
                </div>

                <form action="${pageContext.request.contextPath}/addresses"
                      method="post"
                      class="address-form">

                    <input type="hidden" name="action" value="add">

                    <div class="form-group">
                        <label for="addressLine1">House / Street Address *</label>
                        <textarea id="addressLine1"
                                  name="addressLine1"
                                  rows="3"
                                  maxlength="255"
                                  placeholder="Enter your house number, street and area"
                                  required></textarea>
                    </div>

                    <div class="form-group">
                        <label for="city">City *</label>
                        <input type="text"
                               id="city"
                               name="city"
                               maxlength="100"
                               placeholder="Enter your city"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="state">State</label>
                        <input type="text"
                               id="state"
                               name="state"
                               maxlength="100"
                               placeholder="Enter your state">
                    </div>

                    <div class="form-group">
                        <label for="postalCode">Postal Code</label>
                        <input type="text"
                               id="postalCode"
                               name="postalCode"
                               maxlength="15"
                               placeholder="Enter postal code">
                    </div>

                    <div class="form-group">
                        <label for="country">Country</label>
                        <input type="text"
                               id="country"
                               name="country"
                               value="India"
                               maxlength="100">
                    </div>

                    <button type="submit" class="profile-primary-button">
                        <i class="fa-solid fa-plus"></i>
                        Save Address
                    </button>
                </form>
            </section>

        </div>

        <!-- Change Password -->
        <section class="profile-card password-card">
            <div class="profile-card-heading">
                <div>
                    <span class="eyebrow">ACCOUNT SECURITY</span>
                    <h2>Change Password</h2>
                </div>
                <i class="fa-solid fa-lock"></i>
            </div>

            <form action="${pageContext.request.contextPath}/profile/change-password"
                  method="post"
                  class="address-form">

                <div class="form-group">
                    <label for="currentPassword">Current Password *</label>
                    <input type="password"
                           id="currentPassword"
                           name="currentPassword"
                           autocomplete="current-password"
                           placeholder="Enter your current password"
                           required>
                </div>

                <div class="form-group">
                    <label for="newPassword">New Password *</label>
                    <input type="password"
                           id="newPassword"
                           name="newPassword"
                           minlength="8"
                           autocomplete="new-password"
                           placeholder="Enter your new password"
                           required>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm New Password *</label>
                    <input type="password"
                           id="confirmPassword"
                           name="confirmPassword"
                           minlength="8"
                           autocomplete="new-password"
                           placeholder="Confirm your new password"
                           required>
                </div>

                <button type="submit" class="profile-primary-button">
                    <i class="fa-solid fa-key"></i>
                    Update Password
                </button>
            </form>
        </section>

        <!-- Saved Addresses -->
        <section class="profile-card saved-addresses">
            <div class="profile-card-heading">
                <div>
                    <span class="eyebrow">YOUR LOCATIONS</span>
                    <h2>Saved Addresses</h2>
                </div>
                <i class="fa-solid fa-house"></i>
            </div>

            <c:choose>
                <c:when test="${empty addresses}">
                    <div class="address-empty">
                        <i class="fa-solid fa-house-circle-exclamation"></i>
                        <h3>No addresses yet</h3>
                        <p>Add your first delivery address using the form above.</p>
                    </div>
                </c:when>

                <c:otherwise>
                    <div class="saved-address-list">

                        <c:forEach var="address" items="${addresses}">
                            <article class="saved-address-item">

                                <div class="saved-address-heading">
                                    <h3>
                                        <i class="fa-solid fa-location-dot"></i>
                                        Delivery Address
                                    </h3>

                                    <c:if test="${address.defaultAddress}">
                                        <span class="default-address-label">
                                            Default Address
                                        </span>
                                    </c:if>
                                </div>

                                <p>
                                    <c:out value="${address.addressLine1}" />
                                </p>

                                <p>
                                    <c:out value="${address.city}" />
                                    <c:if test="${not empty address.state}">
                                        , <c:out value="${address.state}" />
                                    </c:if>
                                </p>

                                <p>
                                    <c:out value="${address.postalCode}" />
                                    <c:if test="${not empty address.country}">
                                        , <c:out value="${address.country}" />
                                    </c:if>
                                </p>

                                <!-- Edit Address -->
                                <details class="edit-address-details">
                                    <summary>
                                        <i class="fa-solid fa-pen"></i>
                                        Edit Address
                                    </summary>

                                    <form action="${pageContext.request.contextPath}/addresses"
                                          method="post"
                                          class="address-form">

                                        <input type="hidden"
                                               name="action"
                                               value="update">

                                        <input type="hidden"
                                               name="addressId"
                                               value="${address.addressId}">

                                        <div class="form-group">
                                            <label>House / Street Address *</label>
                                            <textarea name="addressLine1"
                                                      rows="3"
                                                      maxlength="255"
                                                      required><c:out value="${address.addressLine1}" /></textarea>
                                        </div>

                                        <div class="form-group">
                                            <label>City *</label>
                                            <input type="text"
                                                   name="city"
                                                   maxlength="100"
                                                   value="<c:out value='${address.city}' />"
                                                   required>
                                        </div>

                                        <div class="form-group">
                                            <label>State</label>
                                            <input type="text"
                                                   name="state"
                                                   maxlength="100"
                                                   value="<c:out value='${address.state}' />">
                                        </div>

                                        <div class="form-group">
                                            <label>Postal Code</label>
                                            <input type="text"
                                                   name="postalCode"
                                                   maxlength="15"
                                                   value="<c:out value='${address.postalCode}' />">
                                        </div>

                                        <div class="form-group">
                                            <label>Country</label>
                                            <input type="text"
                                                   name="country"
                                                   maxlength="100"
                                                   value="<c:out value='${address.country}' />">
                                        </div>

                                        <button type="submit"
                                                class="profile-primary-button">
                                            Save Changes
                                        </button>
                                    </form>
                                </details>

                                <div class="address-actions">

                                    <c:if test="${not address.defaultAddress}">
                                        <form action="${pageContext.request.contextPath}/addresses"
                                              method="post">

                                            <input type="hidden"
                                                   name="action"
                                                   value="default">

                                            <input type="hidden"
                                                   name="addressId"
                                                   value="${address.addressId}">

                                            <button type="submit"
                                                    class="profile-secondary-button">
                                                Set as Default
                                            </button>
                                        </form>
                                    </c:if>

                                    <form action="${pageContext.request.contextPath}/addresses"
                                          method="post"
                                          onsubmit="return confirm('Are you sure you want to delete this address?');">

                                        <input type="hidden"
                                               name="action"
                                               value="delete">

                                        <input type="hidden"
                                               name="addressId"
                                               value="${address.addressId}">

                                        <button type="submit"
                                                class="profile-delete-button">
                                            <i class="fa-solid fa-trash"></i>
                                            Delete
                                        </button>
                                    </form>

                                </div>

                            </article>
                        </c:forEach>

                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <div class="profile-footer">
            <a href="${pageContext.request.contextPath}/home">
                <i class="fa-solid fa-arrow-left"></i>
                Continue Shopping
            </a>
        </div>

    </div>
</section>
