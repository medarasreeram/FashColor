
package com.fashcolor.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.AddressDAO;
import com.fashcolor.model.Address;
import com.fashcolor.util.DBConnection;

public class AddressDAOImpl implements AddressDAO {

    @Override
    public boolean addAddress(Address address) {

        String sql = "INSERT INTO addresses "
                + "(user_id, address_line, city, state, postal_code, "
                + "country, is_default) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, address.getUserId());
            ps.setString(2, address.getAddressLine1());
            ps.setString(3, address.getCity());
            ps.setString(4, address.getState());
            ps.setString(5, address.getPostalCode());
            ps.setString(6, address.getCountry());
            ps.setBoolean(7, address.isDefaultAddress());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Address getAddressById(int addressId) {

        String sql = "SELECT * FROM addresses WHERE address_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, addressId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAddress(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Address> getAddressesByUserId(int userId) {

        List<Address> addresses = new ArrayList<>();

        String sql = "SELECT * FROM addresses WHERE user_id = ? "
                + "ORDER BY is_default DESC, address_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    addresses.add(mapAddress(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return addresses;
    }

    @Override
    public Address getDefaultAddress(int userId) {

        String sql = "SELECT * FROM addresses "
                + "WHERE user_id = ? AND is_default = TRUE LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAddress(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean updateAddress(Address address) {

        String sql = "UPDATE addresses SET address_line = ?, city = ?, "
                + "state = ?, postal_code = ?, country = ? "
                + "WHERE address_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, address.getAddressLine1());
            ps.setString(2, address.getCity());
            ps.setString(3, address.getState());
            ps.setString(4, address.getPostalCode());
            ps.setString(5, address.getCountry());
            ps.setInt(6, address.getAddressId());
            ps.setInt(7, address.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean setDefaultAddress(int userId, int addressId) {

        String updateSql = "UPDATE addresses SET is_default = FALSE "
                + "WHERE user_id = ?";

        String setSql = "UPDATE addresses SET is_default = TRUE "
                + "WHERE user_id = ? AND address_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement updatePs = con.prepareStatement(updateSql);
                 PreparedStatement setPs = con.prepareStatement(setSql)) {

                updatePs.setInt(1, userId);
                updatePs.executeUpdate();

                setPs.setInt(1, userId);
                setPs.setInt(2, addressId);

                int rowsUpdated = setPs.executeUpdate();

                if (rowsUpdated > 0) {
                    con.commit();
                    return true;
                }

                con.rollback();
                return false;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean addressBelongsToUser(int userId, int addressId) {

        String sql = "SELECT COUNT(*) FROM addresses "
                + "WHERE user_id = ? AND address_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, addressId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteAddress(int addressId) {

        String sql = "DELETE FROM addresses WHERE address_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, addressId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteAddressesByUserId(int userId) {

        String sql = "DELETE FROM addresses WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private Address mapAddress(ResultSet rs) throws SQLException {

        Address address = new Address();

        address.setAddressId(rs.getInt("address_id"));
        address.setUserId(rs.getInt("user_id"));

        address.setAddressLine1(rs.getString("address_line"));
        address.setAddressLine2(null);

        address.setCity(rs.getString("city"));
        address.setState(rs.getString("state"));
        address.setPostalCode(rs.getString("postal_code"));
        address.setCountry(rs.getString("country"));

        address.setDefaultAddress(rs.getBoolean("is_default"));

        // These columns do not exist in the current database table.
        address.setCreatedAt(null);
        address.setUpdatedAt(null);

        return address;
    }
}
