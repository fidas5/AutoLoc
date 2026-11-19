
package tn.esprit.autoloc.autolocapi.service.decorator;

import java.math.BigDecimal;

public class AssuranceDecorator extends LocationDecorator {

    private static final BigDecimal PRIX_ASSURANCE =
            new BigDecimal("25.00");

    public AssuranceDecorator(Location location) {
        super(location);
    }

    @Override
    public BigDecimal calculerPrix() {
        return super.calculerPrix().add(PRIX_ASSURANCE);
    }
}
