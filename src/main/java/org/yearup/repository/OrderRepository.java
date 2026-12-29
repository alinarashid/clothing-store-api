package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Order;

// Saves and finds orders in the database.
// Spring writes the code for us, so there's nothing inside.
@Repository
public interface OrderRepository extends JpaRepository<Order , Integer>
{
}