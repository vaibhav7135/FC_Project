package com.metropulse.model;

import com.metropulse.model.enums.Role;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @Column(length = 30)
    private String assignedStationCode;

    @OneToOne(mappedBy = "owner", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private MetroSmartCard smartCard;

    @OneToMany(mappedBy = "commuter", fetch = FetchType.LAZY)
    private List<JourneyTicket> journeyTickets = new ArrayList<>();

    public User() {
    }

    public User(String fullName, String email, String phone, String password, Role role) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getAssignedStationCode() { return assignedStationCode; }
    public void setAssignedStationCode(String assignedStationCode) { this.assignedStationCode = assignedStationCode; }

    public MetroSmartCard getSmartCard() { return smartCard; }
    public void setSmartCard(MetroSmartCard smartCard) { this.smartCard = smartCard; }

    public List<JourneyTicket> getJourneyTickets() { return journeyTickets; }
    public void setJourneyTickets(List<JourneyTicket> journeyTickets) { this.journeyTickets = journeyTickets; }
}
