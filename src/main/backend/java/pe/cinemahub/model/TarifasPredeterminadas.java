package pe.cinemahub.model;
import java.math.BigDecimal;
import java.util.Map;
public final class TarifasPredeterminadas {
    private TarifasPredeterminadas() {}
    public static final Map<String,BigDecimal> PRECIOS=Map.of(
        "NINO",new BigDecimal("12.00"),
        "ADULTO",new BigDecimal("16.00"),
        "ADULTO_MAYOR",new BigDecimal("14.00"),
        "CONADIS",new BigDecimal("12.00")
    );
}
