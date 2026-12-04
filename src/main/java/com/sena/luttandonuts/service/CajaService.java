package com.sena.luttandonuts.service;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Servicio para gestionar apertura, consulta de movimientos y cierre de caja.
 */
@Service
@RequiredArgsConstructor
public class CajaService {

	private final CajaRepository cajas;
	private final PagoRepository pagos;
	private final GastoRepository gastos;
	private final UsuarioRepository usuarios;

	public Map<String, Object> obtenerResumenActual() {
		Caja caja = cajas.findFirstByEstadoOrderByFechaAperturaDesc(CajaEstadoEnum.ABIERTA)
				.orElseGet(() -> cajas.findAllByOrderByFechaAperturaDesc().stream().findFirst().orElse(null));

		if (caja == null) {
			Map<String, Object> vacia = new LinkedHashMap<>();
			vacia.put("abierta", false);
			vacia.put("dineroBase", BigDecimal.ZERO);
			vacia.put("totalIngresos", BigDecimal.ZERO);
			vacia.put("totalEgresos", BigDecimal.ZERO);
			vacia.put("saldoActual", BigDecimal.ZERO);
			vacia.put("movimientos", List.of());
			return vacia;
		}

		List<Map<String, Object>> movs = new ArrayList<>();
		movs.add(crearMovimiento(caja.getFechaApertura(), "Ingreso", "Apertura de caja", caja.getDineroBase(), null));

		for (Pago p : pagos.findByIdCajaOrderByFechaPagoDesc(caja.getIdCaja())) {
			if (p.getEstado() == PagoEstadoEnum.REGISTRADO) {
				movs.add(crearMovimiento(p.getFechaPago(), "Ingreso",
						"Venta #V-" + String.format("%04d", p.getIdPedido()) + " (" + p.getMetodoPago().valor + ")",
						p.getValorPagado(), null));
			}
		}

		for (Gasto g : gastos.findByIdCajaOrderByFechaDesc(caja.getIdCaja())) {
			movs.add(crearMovimiento(g.getFecha(), "Egreso", g.getDescripcion(), null, g.getValor()));
		}

		movs.sort(Comparator.comparing(m -> (LocalDateTime) m.get("fechaOrden")));
		BigDecimal saldo = BigDecimal.ZERO;
		for (Map<String, Object> m : movs) {
			BigDecimal ing = (BigDecimal) m.get("ingreso");
			BigDecimal egr = (BigDecimal) m.get("egreso");
			if (ing != null) saldo = saldo.add(ing);
			if (egr != null) saldo = saldo.subtract(egr);
			m.put("saldo", saldo);
		}
		Collections.reverse(movs);

		BigDecimal totalIngresosConBase = caja.getDineroBase().add(caja.getTotalIngresos());
		BigDecimal saldoActual = totalIngresosConBase.subtract(caja.getTotalEgresos());

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("idCaja", caja.getIdCaja());
		res.put("abierta", caja.getEstado() == CajaEstadoEnum.ABIERTA);
		res.put("estado", caja.getEstado().valor);
		res.put("fechaApertura", caja.getFechaApertura());
		res.put("fechaCierre", caja.getFechaCierre());
		res.put("dineroBase", caja.getDineroBase());
		res.put("totalIngresos", totalIngresosConBase);
		res.put("totalVentas", caja.getTotalIngresos());
		res.put("totalEgresos", caja.getTotalEgresos());
		res.put("saldoActual", saldoActual);
		res.put("totalFinal", caja.getTotalFinal());
		res.put("movimientos", movs);
		return res;
	}

	@Transactional
	public Caja abrirCaja(BigDecimal dineroBase, Integer idUsuario) {
		if (dineroBase != null && dineroBase.signum() < 0) {
			throw new OperacionException("La base inicial no puede ser negativa");
		}
		BigDecimal base = dineroBase != null ? dineroBase : BigDecimal.ZERO;
		Integer usuarioId = idUsuario != null ? idUsuario
				: usuarios.findAllByOrderByIdUsuarioAsc().stream().findFirst()
						.map(Usuario::getIdUsuario)
						.orElseThrow(() -> new OperacionException("No hay usuario disponible para abrir caja"));

		Optional<Caja> abiertaOpt = cajas.findFirstByEstadoOrderByFechaAperturaDesc(CajaEstadoEnum.ABIERTA);
		if (abiertaOpt.isPresent()) {
			Caja abierta = abiertaOpt.get();
			if (abierta.getTotalIngresos().signum() == 0 && abierta.getTotalEgresos().signum() == 0) {
				abierta.setDineroBase(base);
				abierta.setFechaApertura(LocalDateTime.now());
				abierta.setIdUsuario(usuarioId);
				return cajas.save(abierta);
			}
			BigDecimal esperado = abierta.getDineroBase().add(abierta.getTotalIngresos()).subtract(abierta.getTotalEgresos());
			abierta.setFechaCierre(LocalDateTime.now());
			abierta.setTotalFinal(esperado);
			abierta.setEstado(CajaEstadoEnum.CERRADA);
			cajas.save(abierta);
		}

		Caja c = new Caja();
		c.setFechaApertura(LocalDateTime.now());
		c.setDineroBase(base);
		c.setTotalIngresos(BigDecimal.ZERO);
		c.setTotalEgresos(BigDecimal.ZERO);
		c.setEstado(CajaEstadoEnum.ABIERTA);
		c.setIdUsuario(usuarioId);
		return cajas.save(c);
	}

	@Transactional
	public Map<String, Object> cerrarCaja(BigDecimal dineroContado, String observaciones) {
		Caja caja = cajas.findFirstByEstadoOrderByFechaAperturaDesc(CajaEstadoEnum.ABIERTA)
				.orElseThrow(() -> new OperacionException("No hay una caja abierta actualmente"));
		if (dineroContado == null || dineroContado.signum() < 0) {
			throw new OperacionException("Ingresa un monto contado válido");
		}
		BigDecimal esperado = caja.getDineroBase().add(caja.getTotalIngresos()).subtract(caja.getTotalEgresos());
		caja.setFechaCierre(LocalDateTime.now());
		caja.setTotalFinal(dineroContado);
		caja.setEstado(CajaEstadoEnum.CERRADA);
		cajas.save(caja);

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("idCaja", caja.getIdCaja());
		res.put("dineroEsperado", esperado);
		res.put("dineroContado", dineroContado);
		res.put("diferencia", dineroContado.subtract(esperado));
		res.put("observaciones", observaciones);
		return res;
	}

	private Map<String, Object> crearMovimiento(LocalDateTime fecha, String tipo, String descripcion,
			BigDecimal ingreso, BigDecimal egreso) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("fechaOrden", fecha);
		m.put("fecha", fecha);
		m.put("tipo", tipo);
		m.put("descripcion", descripcion);
		m.put("ingreso", ingreso);
		m.put("egreso", egreso);
		return m;
	}
}
