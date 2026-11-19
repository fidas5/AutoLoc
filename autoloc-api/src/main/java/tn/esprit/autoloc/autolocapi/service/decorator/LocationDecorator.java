
package tn.esprit.autoloc.autolocapi.service.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class LocationDecorator implements Location {

    protected final Location location;

    protected LocationDecorator(Location location) {
        this.location = Objects.requireNonNull(
                location, "La location est obligatoire");
    }

    @Override
    public BigDecimal calculerPrix() {
        return location.calculerPrix();
    }
}
