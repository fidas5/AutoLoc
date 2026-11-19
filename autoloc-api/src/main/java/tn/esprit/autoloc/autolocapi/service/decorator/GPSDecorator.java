
package tn.esprit.autoloc.autolocapi.service.decorator;

import java.math.BigDecimal;

public class GPSDecorator extends LocationDecorator {

    private static final BigDecimal PRIX_GPS =
            new BigDecimal("15.00");

    public GPSDecorator(Location location) {
        super(location);
    }

    @Override
    public BigDecimal calculerPrix() {
        return super.calculerPrix().add(PRIX_GPS);
    }
}
