/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bodega.monitorv1.Controlador;

import com.bodega.monitorv1.configuracion.DatosEntrada;
import com.bodega.monitorv1.modelos.Dispositivo;
import com.bodega.monitorv1.repository.DispositivoRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Scanner;

/**
 *
 * @author yordin
 */
public class ControladorGeneral {

    private Scanner in = new Scanner(System.in);
    private DispositivoRepository repo;
    private DatosEntrada verf;

    public ControladorGeneral(DispositivoRepository repo, DatosEntrada verf) {
        this.verf = verf;
        this.repo = repo;
    }

    public void ObtenerDispositivosOganizadosPorId() {

        Map<Integer, Dispositivo> dispositivos = repo.obtenerOrdenados();

        if (dispositivos.isEmpty()) {
            System.out.println("no se ha hecho ningun escaneo de IP para mostrar en orden");
            return;
        }

        for (Map.Entry<Integer, Dispositivo> u : dispositivos.entrySet()) {

            Integer id = u.getKey();
            Dispositivo dispositivo = u.getValue();
            LocalDateTime hora = dispositivo.getFechaDeteccion();
            DateTimeFormatter formato
                    = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            System.out.println(
                    "ID: " + id
                    + " | IP: " + dispositivo.getIp()
                    + " | FECHA " + hora.format(formato)
                    + " | NOMBRE " + dispositivo.getSobrenombre()
            );
        }

    }

    public void CambiarSobreNombre() {

        System.out.println(" diguite el id del dispoitivo que desea nombrar ");
        int ID = verf.manejoErrores();

        Dispositivo dispositivo = buscar(ID);

        if (dispositivo == null) {
            System.out.println(" dispositivo no encontrado ");
            return;
        }

        System.out.println(" el nombre actual del dispositivo es : " + dispositivo.getSobrenombre()
                + " deseas cambiarlo ? 1/si  0/no");

        int answ = verf.manejoErrores();

        if (answ == 0) {
            return;
        }

        System.out.println(" diguite el nombre del dipositivo");
        String nombre = in.nextLine();
        dispositivo.setSobrenombre(nombre);

        System.out.println(" el nuevo nombre del dispositivo " + ID + " es : " + nombre);
    }
    

    public void BuscarDispositivoPorId() {

        System.out.println(" diguite el id del dipositivo que desea buscar ");
        int ID = verf.manejoErrores();

        Dispositivo dispositivo = buscar(ID);
        
        if (dispositivo == null) {
            System.out.println(" dispositivo no encontrado ");
            return;
        }
        
        System.out.println(dispositivo.toString());
    }
    
    

    private Dispositivo buscar(int ID) {

        Dispositivo dispositivo = repo.obtenerDispositivoPorId(ID);

            return dispositivo;
    }

}
