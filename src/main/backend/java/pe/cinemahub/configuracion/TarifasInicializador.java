package pe.cinemahub.configuracion;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
@Order(2)
public class TarifasInicializador implements CommandLineRunner {
    private final FuncionRepositorio funciones;private final TarifaRepositorio tarifas;
    public TarifasInicializador(FuncionRepositorio f,TarifaRepositorio t){funciones=f;tarifas=t;}
    @Override @Transactional public void run(String... args){
        for(var funcion:funciones.findAll()){
            var activas=tarifas.findByFuncionIdFuncionAndActivaTrue(funcion.idFuncion);
            boolean migrarTarifaBase=activas.isEmpty()||(activas.size()==1&&"ADULTO".equals(activas.getFirst().categoria));
            for(var precio:TarifasPredeterminadas.PRECIOS.entrySet()){
                var tarifa=tarifas.findByFuncionIdFuncionAndCategoria(funcion.idFuncion,precio.getKey()).orElseGet(Tarifa::new);
                boolean nueva=tarifa.idTarifa==null;tarifa.funcion=funcion;tarifa.categoria=precio.getKey();
                if(nueva||migrarTarifaBase||!tarifa.activa)tarifa.precio=precio.getValue();
                tarifa.activa=true;tarifas.save(tarifa);
                if("ADULTO".equals(tarifa.categoria))funcion.tarifaBase=tarifa.precio;
            }
            funciones.save(funcion);
        }
    }
}
