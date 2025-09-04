package com.entrenamientospring.fullstackentrenamiento.interfaces;

import com.entrenamientospring.fullstackentrenamiento.models.Factura;
import com.entrenamientospring.fullstackentrenamiento.models.FacturaHasProducto;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacturaHasProductoInterface extends JpaRepository<FacturaHasProducto, Long> {

	// Find by factura
	List<FacturaHasProducto> findByFactura(Factura factura);

	// Find by factura id
	List<FacturaHasProducto> findByFacturaId(Long facturaId);

	// Find by producto
	List<FacturaHasProducto> findByProducto(Producto producto);

	// Find by producto id
	List<FacturaHasProducto> findByProductoId(Long productoId);

	// Find by factura and producto
	Optional<FacturaHasProducto> findByFacturaAndProducto(Factura factura, Producto producto);

	// Find by factura id and producto id
	Optional<FacturaHasProducto> findByFacturaIdAndProductoId(Long facturaId, Long productoId);

	// Get all items for a factura with producto details
	@Query("SELECT fhp FROM FacturaHasProducto fhp LEFT JOIN FETCH fhp.producto WHERE fhp.factura.id = :facturaId")
	List<FacturaHasProducto> findByFacturaIdWithProducto(@Param("facturaId") Long facturaId);

	// Calculate total quantity sold for a producto
	@Query("SELECT SUM(fhp.cantidad) FROM FacturaHasProducto fhp WHERE fhp.producto.id = :productoId")
	Integer calculateTotalQuantitySoldByProducto(@Param("productoId") Long productoId);

	// Calculate total sales amount for a producto
	@Query("SELECT SUM(fhp.total) FROM FacturaHasProducto fhp WHERE fhp.producto.id = :productoId")
	Double calculateTotalSalesAmountByProducto(@Param("productoId") Long productoId);

	// Get most sold productos
	@Query("SELECT fhp.producto, SUM(fhp.cantidad) as totalQuantity " +
			"FROM FacturaHasProducto fhp " +
			"GROUP BY fhp.producto " +
			"ORDER BY totalQuantity DESC")
	List<Object[]> findMostSoldProductos();

	// Get best selling productos by revenue
	@Query("SELECT fhp.producto, SUM(fhp.total) as totalRevenue " +
			"FROM FacturaHasProducto fhp " +
			"GROUP BY fhp.producto " +
			"ORDER BY totalRevenue DESC")
	List<Object[]> findBestSellingProductosByRevenue();

	// Get facturaHasProducto with highest quantity
	List<FacturaHasProducto> findTop10ByOrderByCantidadDesc();

	// Get facturaHasProducto with highest total
	List<FacturaHasProducto> findTop10ByOrderByTotalDesc();

	// Count items by factura
	@Query("SELECT COUNT(fhp) FROM FacturaHasProducto fhp WHERE fhp.factura.id = :facturaId")
	Long countByFacturaId(@Param("facturaId") Long facturaId);

	// Count items by producto
	@Query("SELECT COUNT(fhp) FROM FacturaHasProducto fhp WHERE fhp.producto.id = :productoId")
	Long countByProductoId(@Param("productoId") Long productoId);

	// Find productos in a factura
	@Query("SELECT fhp.producto FROM FacturaHasProducto fhp WHERE fhp.factura.id = :facturaId")
	List<Producto> findProductosByFacturaId(@Param("facturaId") Long facturaId);

	// Find facturas containing a producto
	@Query("SELECT fhp.factura FROM FacturaHasProducto fhp WHERE fhp.producto.id = :productoId")
	List<Factura> findFacturasByProductoId(@Param("productoId") Long productoId);
}