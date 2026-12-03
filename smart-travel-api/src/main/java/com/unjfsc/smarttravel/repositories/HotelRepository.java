package com.unjfsc.smarttravel.repositories;

import com.unjfsc.smarttravel.entities.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Integer> {
}
