package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

class OrderTest {

	private Order order;

	@BeforeEach
	public void setUp() {
		order = new Order();
	}

	/*
	 * Helper: builds a mocked Item that belongs to a mocked Product with the given id
	 */
	private Item newItem(long productId, int quantity, double price) {
		Product product = mock(Product.class);
		when(product.getId()).thenReturn(productId);

		Item item = mock(Item.class);
		when(item.getProduct()).thenReturn(product);
		when(item.getQuantity()).thenReturn(quantity);
		when(item.getPrice()).thenReturn(price);
		return item;
	}

	/*
	 * Initialization
	 */

	@Test
	public void newOrderHasEmptyItemsAndNullStatus() {
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	/*
	 * addItem: normal behaviour
	 */

	@Test
	public void addFirstItemAddsItAndSetsStatusToUnconfirmed() throws Exception {
		Item item = newItem(1, 2, 10.0);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertSame(item, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void addItemsOfDifferentProductsAddsBoth() throws Exception {
		Item first = newItem(1, 2, 10.0);
		Item second = newItem(2, 1, 5.0);

		order.addItem(first);
		order.addItem(second);

		assertEquals(2, order.getItems().size());
		assertSame(first, order.getItems().get(0));
		assertSame(second, order.getItems().get(1));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void addItemWithPriceZeroIsAccepted() throws Exception {
		Item item = newItem(1, 1, 0.0);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void addItemWithQuantityOneIsAccepted() throws Exception {
		Item item = newItem(1, 1, 10.0);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	/*
	 * addItem: validation errors
	 */

	@Test
	public void addItemToPlacedOrderThrowsException() {
		order.setStatus(Status.PLACED);
		Item item = newItem(1, 2, 10.0);

		assertNotNull(assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item)));

		assertTrue(order.getItems().isEmpty());
		assertEquals(Status.PLACED, order.getStatus());
	}

	@Test
	public void placedOrderIsCheckedBeforeItemValidity() {
		order.setStatus(Status.PLACED);
		Item invalid = newItem(1, 0, -1.0);

		assertNotNull(assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(invalid)));
	}

	@Test
	public void addItemWithNegativePriceThrowsException() {
		Item item = newItem(1, 2, -0.01);

		assertNotNull(assertThrows(IncorrectItemException.class, () -> order.addItem(item)));

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void addItemWithZeroQuantityThrowsException() {
		Item item = newItem(1, 0, 10.0);

		assertNotNull(assertThrows(IncorrectItemException.class, () -> order.addItem(item)));

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void addItemWithNegativeQuantityThrowsException() {
		Item item = newItem(1, -1, 10.0);

		assertNotNull(assertThrows(IncorrectItemException.class, () -> order.addItem(item)));

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void invalidItemOfExistingProductIsNotMerged() throws Exception {
		Item existing = newItem(1, 2, 10.0);
		order.addItem(existing);
		Item invalid = newItem(1, 0, 10.0);

		assertNotNull(assertThrows(IncorrectItemException.class, () -> order.addItem(invalid)));

		assertEquals(1, order.getItems().size());
		verify(existing, never()).setQuantity(anyInt());
		verify(existing, never()).setPrice(anyDouble());
	}

	/*
	 * addItem: item of an already existing product
	 */

	@Test
	public void addExistingProductWithSamePriceIncrementsQuantity() throws Exception {
		Item existing = newItem(1, 2, 10.0);
		Item duplicate = newItem(1, 3, 10.0);
		order.addItem(existing);

		order.addItem(duplicate);

		assertEquals(1, order.getItems().size());
		assertSame(existing, order.getItems().get(0));
		verify(existing).setQuantity(5);
		verify(existing, never()).setPrice(anyDouble());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void addExistingProductWithHigherPriceKeepsHigherPrice() throws Exception {
		Item existing = newItem(1, 2, 10.0);
		Item duplicate = newItem(1, 3, 12.5);
		order.addItem(existing);

		order.addItem(duplicate);

		assertEquals(1, order.getItems().size());
		assertSame(existing, order.getItems().get(0));
		verify(existing).setQuantity(5);
		verify(existing).setPrice(12.5);
	}

	@Test
	public void addExistingProductWithLowerPriceKeepsExistingPrice() throws Exception {
		Item existing = newItem(1, 2, 10.0);
		Item duplicate = newItem(1, 3, 7.5);
		order.addItem(existing);

		order.addItem(duplicate);

		assertEquals(1, order.getItems().size());
		assertSame(existing, order.getItems().get(0));
		verify(existing).setQuantity(5);
		verify(existing, never()).setPrice(anyDouble());
	}

	@Test
	public void addExistingProductMatchesOnlyTheSameProductId() throws Exception {
		Item first = newItem(1, 2, 10.0);
		Item second = newItem(2, 4, 10.0);
		Item duplicateOfSecond = newItem(2, 1, 10.0);
		order.addItem(first);
		order.addItem(second);

		order.addItem(duplicateOfSecond);

		assertEquals(2, order.getItems().size());
		verify(first, never()).setQuantity(anyInt());
		verify(second).setQuantity(5);
	}

	/*
	 * removeItem
	 */

	@Test
	public void removeOnlyItemEmptiesListAndSetsStatusToNull() throws Exception {
		Item item = newItem(1, 2, 10.0);
		order.addItem(item);

		order.removeItem(item);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void removeOneOfSeveralItemsKeepsTheOthersAndStatus() throws Exception {
		Item first = newItem(1, 2, 10.0);
		Item second = newItem(2, 1, 5.0);
		order.addItem(first);
		order.addItem(second);

		order.removeItem(first);

		assertEquals(1, order.getItems().size());
		assertSame(second, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void removeItemFromEmptyOrderThrowsException() {
		Item item = newItem(1, 2, 10.0);

		assertNotNull(assertThrows(NonExistingItemException.class, () -> order.removeItem(item)));

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void removeNonExistingItemThrowsExceptionAndLeavesOrderUnchanged() throws Exception {
		Item existing = newItem(1, 2, 10.0);
		order.addItem(existing);
		Item other = newItem(2, 1, 5.0);

		assertNotNull(assertThrows(NonExistingItemException.class, () -> order.removeItem(other)));

		assertEquals(1, order.getItems().size());
		assertSame(existing, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void removeItemIdentifiesItByProductId() throws Exception {
		Item existing = newItem(1, 2, 10.0);
		order.addItem(existing);
		Item sameProductDifferentObject = newItem(1, 7, 3.0);

		order.removeItem(sameProductDifferentObject);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	/*
	 * Getters and setters
	 */

	@Test
	public void setStatusUpdatesStatus() {
		order.setStatus(Status.PLACED);

		assertEquals(Status.PLACED, order.getStatus());
	}

}