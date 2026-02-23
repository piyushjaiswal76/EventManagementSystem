package com.example.Event.Management.System.repository;

import com.example.Event.Management.System.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}

