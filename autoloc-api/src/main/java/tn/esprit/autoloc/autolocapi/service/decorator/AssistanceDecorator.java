
package tn.esprit.autoloc.autolocapi.service.decorator;

import java.math.BigDecimal;

public class AssistanceDecorator extends LocationDecorator {

    private static final BigDecimal PRIX_ASSISTANCE =
            new BigDecimal("10.00");

    public AssistanceDecorator(Location location) {
        super(location);
    }

    @Override
    public BigDecimal calculerPrix() {
        return super.calculerPrix().add(PRIX_ASSISTANCE);
    }
}
