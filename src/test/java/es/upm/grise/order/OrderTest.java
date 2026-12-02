package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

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

	private Product createProduct(long id) {
		Product product = mock(Product.class);
		when(product.getId()).thenReturn(id);
		return product;
	}

	private Item createItem(Product product, double initialPrice, int initialQuantity) {
		Item item = mock(Item.class);
		AtomicReference<Double> price = new AtomicReference<>(initialPrice);
		AtomicInteger quantity = new AtomicInteger(initialQuantity);

		when(item.getProduct()).thenReturn(product);
		when(item.getPrice()).thenAnswer(invocation -> price.get());
		when(item.getQuantity()).thenAnswer(invocation -> quantity.get());
		doAnswer(invocation -> {
			price.set(invocation.getArgument(0));
			return null;
		}).when(item).setPrice(anyDouble());
		doAnswer(invocation -> {
			quantity.set(invocation.getArgument(0));
			return null;
		}).when(item).setQuantity(anyInt());

		return item;
	}

	@Test
	void testConstructorInitializesEmptyItemsAndNullStatus() {
		assertNotNull(order.getItems());
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void testAddFirstItemAddsToListAndSetsStatusUnconfirmed() throws Exception {
		Product product = createProduct(1L);
		Item item = createItem(product, 15.50, 2);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertTrue(order.getItems().contains(item));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddItemWithZeroPriceIsAllowed() throws Exception {
		Product product = createProduct(1L);
		Item item = createItem(product, 0.0, 1);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertEquals(0.0, order.getItems().get(0).getPrice());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddMultipleDistinctItems() throws Exception {
		Item item1 = createItem(createProduct(1L), 10.0, 1);
		Item item2 = createItem(createProduct(2L), 20.0, 3);

		order.addItem(item1);
		order.addItem(item2);

		assertEquals(2, order.getItems().size());
		assertTrue(order.getItems().contains(item1));
		assertTrue(order.getItems().contains(item2));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddItemToPlacedOrderThrowsCannotAddItemsToPlacedOrderException() {
		order.setStatus(Status.PLACED);
		Item item = createItem(createProduct(1L), 10.0, 1);

		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertEquals(Status.PLACED, order.getStatus());
	}

	@Test
	void testAddItemToNonEmptyPlacedOrderThrowsCannotAddItemsToPlacedOrderException() throws Exception {
		Item existingItem = createItem(createProduct(1L), 10.0, 2);
		Item newItem = createItem(createProduct(2L), 15.0, 1);
		order.addItem(existingItem);
		order.setStatus(Status.PLACED);

		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(newItem));
		assertEquals(1, order.getItems().size());
		assertTrue(order.getItems().contains(existingItem));
		assertEquals(Status.PLACED, order.getStatus());
	}

	@Test
	void testAddItemWithNegativePriceThrowsIncorrectItemException() {
		Item item = createItem(createProduct(1L), -0.01, 1);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void testAddItemWithZeroQuantityThrowsIncorrectItemException() {
		Item item = createItem(createProduct(1L), 10.0, 0);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void testAddItemWithNegativeQuantityThrowsIncorrectItemException() {
		Item item = createItem(createProduct(1L), 10.0, -3);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void testAddExistingItemWithSamePriceIncrementsQuantity() throws Exception {
		Product product = createProduct(1L);
		Item existingItem = createItem(product, 12.50, 2);
		Item newItem = createItem(product, 12.50, 3);

		order.addItem(existingItem);
		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		assertEquals(5, existingItem.getQuantity());
		assertEquals(12.50, existingItem.getPrice());
		verify(existingItem).setQuantity(5);
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddExistingItemWithHigherPriceIncrementsQuantityAndUpdatesPrice() throws Exception {
		Product product = createProduct(1L);
		Item existingItem = createItem(product, 10.0, 2);
		Item newItem = createItem(product, 25.0, 4);

		order.addItem(existingItem);
		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		assertEquals(6, existingItem.getQuantity());
		assertEquals(25.0, existingItem.getPrice());
		verify(existingItem).setQuantity(6);
		verify(existingItem).setPrice(25.0);
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddExistingItemWithLowerPriceIncrementsQuantityAndKeepsHigherPrice() throws Exception {
		Product product = createProduct(1L);
		Item existingItem = createItem(product, 25.0, 2);
		Item newItem = createItem(product, 10.0, 4);

		order.addItem(existingItem);
		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		assertEquals(6, existingItem.getQuantity());
		assertEquals(25.0, existingItem.getPrice());
		verify(existingItem).setQuantity(6);
		verify(existingItem, never()).setPrice(10.0);
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddExistingItemWithDifferentProductInstancesSameIdMergesItem() throws Exception {
		Item existingItem = createItem(createProduct(42L), 15.0, 1);
		Item newItem = createItem(createProduct(42L), 30.0, 2);

		order.addItem(existingItem);
		order.addItem(newItem);

		assertEquals(1, order.getItems().size());
		assertEquals(3, existingItem.getQuantity());
		assertEquals(30.0, existingItem.getPrice());
		verify(existingItem).setQuantity(3);
		verify(existingItem).setPrice(30.0);
	}

	@Test
	void testRemoveOnlyItemEmptiesListAndSetsStatusNull() throws Exception {
		Item item = createItem(createProduct(1L), 10.0, 1);
		order.addItem(item);

		order.removeItem(item);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void testRemoveOneOfMultipleItemsKeepsRemainingAndStatusUnconfirmed() throws Exception {
		Item item1 = createItem(createProduct(1L), 10.0, 1);
		Item item2 = createItem(createProduct(2L), 20.0, 2);
		order.addItem(item1);
		order.addItem(item2);

		order.removeItem(item1);

		assertEquals(1, order.getItems().size());
		assertFalse(order.getItems().contains(item1));
		assertTrue(order.getItems().contains(item2));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testAddItemAfterRemovingAllItemsSetsStatusUnconfirmedAgain() throws Exception {
		Item item1 = createItem(createProduct(1L), 10.0, 1);
		Item item2 = createItem(createProduct(2L), 20.0, 1);

		order.addItem(item1);
		order.removeItem(item1);
		assertNull(order.getStatus());

		order.addItem(item2);
		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testRemoveItemFromEmptyOrderThrowsNonExistingItemException() {
		Item item = createItem(createProduct(1L), 10.0, 1);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void testRemoveNonExistingItemFromNonEmptyOrderThrowsNonExistingItemException() throws Exception {
		Item item1 = createItem(createProduct(1L), 10.0, 1);
		Item item2 = createItem(createProduct(2L), 20.0, 1);
		order.addItem(item1);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(item2));
		assertEquals(1, order.getItems().size());
		assertTrue(order.getItems().contains(item1));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void testSetAndGetStatus() {
		order.setStatus(Status.UNCONFIRMED);
		assertEquals(Status.UNCONFIRMED, order.getStatus());

		order.setStatus(Status.PLACED);
		assertEquals(Status.PLACED, order.getStatus());

		order.setStatus(null);
		assertNull(order.getStatus());
	}

}
