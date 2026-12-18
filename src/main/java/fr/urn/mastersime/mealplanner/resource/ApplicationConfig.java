package fr.urn.mastersime.mealplanner.resource;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

// Activation de Jakarta REST : toutes les ressources sont sous /api
@ApplicationPath("/api")
public class ApplicationConfig extends Application {
}
