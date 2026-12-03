package com.freshstart.model;

import com.freshstart.model.enums.BuildingType;
import jakarta.persistence.*;

@Entity
@Table(name = "campus_locations")
public class CampusLocation extends VerifiableContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long locationId;

    @Column(name = "location_name", nullable = false, length = 150)
    private String locationName;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "building_type", nullable = false, length = 50)
    private BuildingType buildingType;

    @Column(name = "map_coordinates", nullable = false, length = 100)
    private String mapCoordinates;

    public Long getLocationId() { return locationId; }
    public void setLocationId(Long locationId) { this.locationId = locationId; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BuildingType getBuildingType() { return buildingType; }
    public void setBuildingType(BuildingType buildingType) { this.buildingType = buildingType; }

    public String getMapCoordinates() { return mapCoordinates; }
    public void setMapCoordinates(String mapCoordinates) { this.mapCoordinates = mapCoordinates; }
}
