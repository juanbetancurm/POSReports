package com.entrenamientospring.fullstackentrenamiento.interfaces;

import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import com.entrenamientospring.fullstackentrenamiento.models.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacturaInterface extends JpaRepository<Factura, Long> {

	// Find facturas by cliente
	List<Factura> findByClienteOrderByFechaDesc(Cliente cliente);

	// Find facturas by cliente id
	List<Factura> findByClienteIdOrderByFechaDesc(Long clienteId);

	// Find facturas by fecha
	List<Factura> findByFechaOrderByIdDesc(LocalDate fecha);

	// Find facturas between dates
	@Query("SELECT f FROM Factura f WHERE f.fecha BETWEEN :startDate AND :endDate ORDER BY f.fecha DESC")
	List<Factura> findByFechaRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate  endDate);

	// Find factura with details (facturaHasProductos)
	@Query("SELECT DISTINCT f FROM Factura f LEFT JOIN FETCH f.facturaHasProductos fhp LEFT JOIN FETCH fhp.producto WHERE f.id = :id")
	Optional<Factura> findByIdWithDetails(@Param("id") Long id);

	// Find facturas with total greater than amount
	List<Factura> findByTotalGreaterThanOrderByTotalDesc(Double amount);

	// Find facturas by total range
	@Query("SELECT f FROM Factura f WHERE f.total BETWEEN :minTotal AND :maxTotal ORDER BY f.fecha DESC")
	List<Factura> findByTotalRange(@Param("minTotal") Double minTotal, @Param("maxTotal") Double maxTotal);

	// Get facturas from today
	@Query("SELECT f FROM Factura f WHERE DATE(f.fecha) = CURRENT_DATE ORDER BY f.id DESC")
	List<Factura> findFacturasFromToday();

	// Get facturas from current month
	@Query("SELECT f FROM Factura f WHERE MONTH(f.fecha) = MONTH(CURRENT_DATE) AND YEAR(f.fecha) = YEAR(CURRENT_DATE)")
	List<Factura> findFacturasFromCurrentMonth();

	// Get facturas from current year
	@Query("SELECT f FROM Factura f WHERE YEAR(f.fecha) = YEAR(CURRENT_DATE)")
	List<Factura> findFacturasFromCurrentYear();

	// Calculate total sales for a period
	@Query("SELECT SUM(f.total) FROM Factura f WHERE f.fecha BETWEEN :startDate AND :endDate")
	Double calculateTotalSales(@Param("startDate") LocalDate  startDate, @Param("endDate") LocalDate  endDate);

	// Calculate total sales for a cliente
	@Query("SELECT SUM(f.total) FROM Factura f WHERE f.cliente.id = :clienteId")
	Double calculateTotalSalesByCliente(@Param("clienteId") Long clienteId);

	// Get top clientes by sales amount
	@Query("SELECT f.cliente, SUM(f.total) as totalSales FROM Factura f GROUP BY f.cliente ORDER BY totalSales DESC")
	List<Object[]> findTopClientesBySales();

	// Count facturas by cliente
	@Query("SELECT COUNT(f) FROM Factura f WHERE f.cliente.id = :clienteId")
	Long countByClienteId(@Param("clienteId") Long clienteId);

	// Get latest facturas
	List<Factura> findTop10ByOrderByFechaDescIdDesc();

	// Search facturas by multiple criteria
	@Query("SELECT f FROM Factura f WHERE " +
			"(:clienteId IS NULL OR f.cliente.id = :clienteId) AND " +
			"(:startDate IS NULL OR f.fecha >= :startDate) AND " +
			"(:endDate IS NULL OR f.fecha <= :endDate) AND " +
			"(:minTotal IS NULL OR f.total >= :minTotal) AND " +
			"(:maxTotal IS NULL OR f.total <= :maxTotal)")
	List<Factura> findByMultipleCriteria(@Param("clienteId") Long clienteId,
										 @Param("startDate") LocalDate  startDate,
										 @Param("endDate") LocalDate  endDate,
										 @Param("minTotal") Double minTotal,
										 @Param("maxTotal") Double maxTotal);
}