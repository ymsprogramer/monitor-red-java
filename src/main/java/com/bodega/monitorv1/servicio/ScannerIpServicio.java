/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bodega.monitorv1.servicio;
 
import com.bodega.monitorv1.configuracion.ConfiguracionRed;
import com.bodega.monitorv1.configuracion.ManejoTemporales;
import com.bodega.monitorv1.modelos.Dispositivo;
import com.bodega.monitorv1.persintencia.DispositivoRepositoryBD;
import com.bodega.monitorv1.repository.DispositivoRepository;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
public class ScannerIpServicio {
 
    private static final int TIMEOUT_PING_MS = 300;
    private static final Logger log = LoggerFactory.getLogger(ScannerIpServicio.class);
 
    private DispositivoRepository repo;
    private ConfiguracionRed config;
    private ManejoTemporales Manejo;
  
    public ScannerIpServicio(DispositivoRepository repo, ConfiguracionRed config, ManejoTemporales Manejo) {
        this.repo = repo;
        this.config = config;
        this.Manejo = Manejo;
    }
 
    public ScannerIpServicio() {
    }
 

    public boolean EscaneoIp() throws Exception {
 
        
        
        if(config.obtenerInterfaz() == null){
            log.warn(" no se detecto ninguna interface de red ");
        return false ;
        }
        
        
        
 
        String red = config.getBaseEscaneo();
        int total = config.IpsUtilizables();
        
        int prefijo = config.getPrefijo();
        if( prefijo != 24 ){
        log.warn(" red no soportada  , !/24");
        return false ;
        }
 
      
 
    
        List<Callable<String>> tareas = new ArrayList<>();
 
        for (int i = 1; i <= total; i++) {
            final String objetivo = red + i;
 
            tareas.add(() -> {
                InetAddress direccion = InetAddress.getByName(objetivo);
 
                if (direccion instanceof Inet4Address ipv4
                        && direccion.isReachable(TIMEOUT_PING_MS)) {
                    return ipv4.getHostAddress();
                }
                return null;
            });
        }
 
       
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
 
            List<Future<String>> resultados = pool.invokeAll(tareas);
 
            
            for (int indice = 0; indice < resultados.size(); indice++) {
 
                String ip = resultados.get(indice).get();
 
                if (ip != null) {
                    Dispositivo temporal = new Dispositivo();
                    temporal.setIp(ip);
 
                    int id = Manejo.generarIdLibre(indice + 1);
                    temporal.setId(id);
 
                   
                    temporal.setFechaDeteccion(LocalDateTime.now());
 
                    repo.guardarmap(id, temporal);
                }
            }
        }
 
       
 
        return true;
    }
 
    public Map<Integer, Dispositivo> obtenerDispositivos() {
        return repo.obtenertodos();
    }
 
    public String IpDetectada() {
        return config.getRed();
    }
 
    public int prefijos() {
        return config.getPrefijo();
    }
}