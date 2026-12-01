
package com.fashcolor.service;

import java.util.List;

import com.fashcolor.dao.AddressDAO;
import com.fashcolor.dao.impl.AddressDAOImpl;
import com.fashcolor.model.Address;

public class AddressService {

    private final AddressDAO addressDAO;

    // Default constructor
    public AddressService() {
        this.addressDAO = new AddressDAOImpl();
    }

    // Constructor for dependency injection
    public AddressService(AddressDAO addressDAO) {
        this.addressDAO = addressDAO;
    }

    // Add a new address
    public boolean addAddress(Address address) {

        if (address == null) {
            throw new IllegalArgumentException("Address cannot be null.");
        }

        if (address.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (address.getAddressLine1() == null ||
                address.getAddressLine1().trim().isEmpty()) {
            throw new IllegalArgumentException("Address line is required.");
        }

        if (address.getCity() == null ||
                address.getCity().trim().isEmpty()) {
            throw new IllegalArgumentException("City is required.");
        }

        return addressDAO.addAddress(address);
    }

    // Get address by ID
    public Address getAddressById(int addressId) {

        if (addressId <= 0) {
            throw new IllegalArgumentException("Invalid address ID.");
        }

        return addressDAO.getAddressById(addressId);
    }

    // Get all addresses of a user
    public List<Address> getAddressesByUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return addressDAO.getAddressesByUserId(userId);
    }

    // Get default address
    public Address getDefaultAddress(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return addressDAO.getDefaultAddress(userId);
    }

    // Update an existing address
    public boolean updateAddress(Address address) {

        if (address == null || address.getAddressId() <= 0) {
            throw new IllegalArgumentException("Invalid address details.");
        }

        if (address.getAddressLine1() == null ||
                address.getAddressLine1().trim().isEmpty()) {
            throw new IllegalArgumentException("Address line is required.");
        }

        if (address.getCity() == null ||
                address.getCity().trim().isEmpty()) {
            throw new IllegalArgumentException("City is required.");
        }

        return addressDAO.updateAddress(address);
    }

    // Set default address
    public boolean setDefaultAddress(int userId, int addressId) {

        if (userId <= 0 || addressId <= 0) {
            throw new IllegalArgumentException("Invalid user or address ID.");
        }

        if (!addressDAO.addressBelongsToUser(userId, addressId)) {
            throw new IllegalArgumentException(
                    "Address does not belong to this user.");
        }

        return addressDAO.setDefaultAddress(userId, addressId);
    }

    // Check address ownership
    public boolean addressBelongsToUser(int userId, int addressId) {

        if (userId <= 0 || addressId <= 0) {
            throw new IllegalArgumentException("Invalid user or address ID.");
        }

        return addressDAO.addressBelongsToUser(userId, addressId);
    }

    // Delete an address
    public boolean deleteAddress(int addressId) {

        if (addressId <= 0) {
            throw new IllegalArgumentException("Invalid address ID.");
        }

        return addressDAO.deleteAddress(addressId);
    }

    // Delete all addresses of a user
    public boolean deleteAddressesByUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return addressDAO.deleteAddressesByUserId(userId);
    }
}
