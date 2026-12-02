package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

class OrderTest {

	private Order order;

	@BeforeEach
	void setUp() {
		order = new Order();
	}

	/*
	 * Helper: creates a mocked item for the product with the given id
	 */
	private Item mockItem(long productId, int quantity, double price) {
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
	void newOrderHasEmptyItemsAndNullStatus() {
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	/*
	 * addItem
	 */

	@Test
	void addFirstItemAddsItAndSetsStatusUnconfirmed() throws Exception {
		Item item = mockItem(1, 2, 10.0);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertSame(item, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addItemToPlacedOrderThrowsException() {
		order.setStatus(Status.PLACED);
		Item item = mockItem(1, 2, 10.0);

		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	void addItemWithNegativePriceThrowsException() {
		Item item = mockItem(1, 2, -0.01);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addItemWithZeroPriceIsAccepted() throws Exception {
		Item item = mockItem(1, 2, 0.0);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addItemWithZeroQuantityThrowsException() {
		Item item = mockItem(1, 0, 10.0);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addItemWithNegativeQuantityThrowsException() {
		Item item = mockItem(1, -3, 10.0);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addItemWithQuantityOneIsAccepted() throws Exception {
		Item item = mockItem(1, 1, 10.0);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
	}

	@Test
	void addDifferentProductsAddsBothItems() throws Exception {
		Item first = mockItem(1, 2, 10.0);
		Item second = mockItem(2, 1, 5.0);

		order.addItem(first);
		order.addItem(second);

		assertEquals(2, order.getItems().size());
		assertSame(first, order.getItems().get(0));
		assertSame(second, order.getItems().get(1));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addExistingItemWithSamePriceIncrementsQuantity() throws Exception {
		Item existing = mockItem(1, 2, 10.0);
		Item newItem = mockItem(1, 3, 10.0);
		order.addItem(existing);

		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		assertSame(existing, order.getItems().get(0));
		verify(existing).setQuantity(5);
		verify(existing, never()).setPrice(anyDouble());
	}

	@Test
	void addExistingItemWithHigherPriceIncrementsQuantityAndKeepsHighestPrice() throws Exception {
		Item existing = mockItem(1, 2, 10.0);
		Item newItem = mockItem(1, 3, 15.0);
		order.addItem(existing);

		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		verify(existing).setQuantity(5);
		verify(existing).setPrice(15.0);
	}

	@Test
	void addExistingItemWithLowerPriceIncrementsQuantityAndKeepsHighestPrice() throws Exception {
		Item existing = mockItem(1, 2, 10.0);
		Item newItem = mockItem(1, 3, 7.0);
		order.addItem(existing);

		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		verify(existing).setQuantity(5);
		verify(existing, never()).setPrice(7.0);
	}

	@Test
	void addIncorrectItemDoesNotModifyExistingItem() throws Exception {
		Item existing = mockItem(1, 2, 10.0);
		Item invalid = mockItem(1, 0, 10.0);
		order.addItem(existing);

		assertThrows(IncorrectItemException.class, () -> order.addItem(invalid));

		assertEquals(1, order.getItems().size());
		verify(existing, never()).setQuantity(2);
	}

	/*
	 * removeItem
	 */

	@Test
	void removeExistingItemRemovesItFromList() throws Exception {
		Item first = mockItem(1, 2, 10.0);
		Item second = mockItem(2, 1, 5.0);
		order.addItem(first);
		order.addItem(second);

		order.removeItem(first);

		assertEquals(1, order.getItems().size());
		assertSame(second, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removeLastItemSetsStatusToNull() throws Exception {
		Item item = mockItem(1, 2, 10.0);
		order.addItem(item);

		order.removeItem(item);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void removeNonExistingItemThrowsException() throws Exception {
		Item inOrder = mockItem(1, 2, 10.0);
		Item notInOrder = mockItem(2, 1, 5.0);
		order.addItem(inOrder);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(notInOrder));

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removeItemFromEmptyOrderThrowsException() {
		Item item = mockItem(1, 2, 10.0);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(item));
		assertNull(order.getStatus());
	}

	@Test
	void removeItemOfSameProductRemovesExistingItem() throws Exception {
		Item existing = mockItem(1, 2, 10.0);
		Item sameProduct = mockItem(1, 5, 12.0);
		order.addItem(existing);

		order.removeItem(sameProduct);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

}
