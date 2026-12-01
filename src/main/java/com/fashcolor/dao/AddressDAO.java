
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Address;

public interface AddressDAO {

    // Add a new address for a user
    boolean addAddress(Address address);

    // Find address by ID
    Address getAddressById(int addressId);

    // Get all addresses belonging to a user
    List<Address> getAddressesByUserId(int userId);

    // Get the default address of a user
    Address getDefaultAddress(int userId);

    // Update existing address
    boolean updateAddress(Address address);

    // Set an address as the default address
    boolean setDefaultAddress(int userId, int addressId);

    // Check whether address belongs to a user
    boolean addressBelongsToUser(int userId, int addressId);

    // Delete address by ID
    boolean deleteAddress(int addressId);

    // Delete all addresses belonging to a user
    boolean deleteAddressesByUserId(int userId);

}
