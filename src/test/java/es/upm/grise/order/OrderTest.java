package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

	private Item createMockItem(long productId, double price, int quantity) {
		Product product = mock(Product.class);
		when(product.getId()).thenReturn(productId);

		Item item = mock(Item.class);
		when(item.getProduct()).thenReturn(product);
		when(item.getPrice()).thenReturn(price);
		when(item.getQuantity()).thenReturn(quantity);
		return item;
	}

	@Test
	void orderInitializationShouldHaveEmptyItemsAndNullStatus() {
		assertNotNull(order.getItems());
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addFirstItemShouldAddItemAndSetStatusToUnconfirmed() throws Exception {
		Item item = createMockItem(1L, 10.0, 2);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertTrue(order.getItems().contains(item));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addItemWithZeroPriceShouldBeAllowed() throws Exception {
		Item item = createMockItem(1L, 0.0, 1);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertSame(item, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addMultipleDistinctItemsShouldKeepAllItemsAndUnconfirmedStatus() throws Exception {
		Item item1 = createMockItem(1L, 10.0, 1);
		Item item2 = createMockItem(2L, 25.5, 3);

		order.addItem(item1);
		order.addItem(item2);

		assertEquals(2, order.getItems().size());
		assertTrue(order.getItems().contains(item1));
		assertTrue(order.getItems().contains(item2));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addItemToPlacedOrderShouldThrowCannotAddItemsToPlacedOrderException() {
		order.setStatus(Status.PLACED);
		Item item = createMockItem(1L, 10.0, 1);

		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertEquals(Status.PLACED, order.getStatus());
	}

	@Test
	void addItemWithNegativePriceShouldThrowIncorrectItemException() {
		Item item = createMockItem(1L, -0.01, 1);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addItemWithZeroQuantityShouldThrowIncorrectItemException() {
		Item item = createMockItem(1L, 10.0, 0);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addItemWithNegativeQuantityShouldThrowIncorrectItemException() {
		Item item = createMockItem(1L, 10.0, -3);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void addExistingItemWithSamePriceShouldIncrementQuantityOnly() throws Exception {
		Item existingItem = createMockItem(1L, 10.0, 2);
		Item duplicateItem = createMockItem(1L, 10.0, 3);

		order.addItem(existingItem);
		order.addItem(duplicateItem);

		assertEquals(1, order.getItems().size());
		assertSame(existingItem, order.getItems().get(0));
		verify(existingItem).setQuantity(5);
		verify(existingItem, never()).setPrice(anyDouble());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addExistingItemWithHigherPriceShouldIncrementQuantityAndUpdatePrice() throws Exception {
		Item existingItem = createMockItem(1L, 10.0, 2);
		Item higherPriceItem = createMockItem(1L, 15.5, 4);

		order.addItem(existingItem);
		order.addItem(higherPriceItem);

		assertEquals(1, order.getItems().size());
		assertSame(existingItem, order.getItems().get(0));
		verify(existingItem).setQuantity(6);
		verify(existingItem).setPrice(15.5);
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addExistingItemWithLowerPriceShouldIncrementQuantityAndKeepHighestPrice() throws Exception {
		Item existingItem = createMockItem(1L, 20.0, 2);
		Item lowerPriceItem = createMockItem(1L, 12.0, 5);

		order.addItem(existingItem);
		order.addItem(lowerPriceItem);

		assertEquals(1, order.getItems().size());
		assertSame(existingItem, order.getItems().get(0));
		verify(existingItem).setQuantity(7);
		verify(existingItem, never()).setPrice(anyDouble());
		assertEquals(20.0, existingItem.getPrice());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removeLastItemShouldEmptyListAndSetStatusToNull() throws Exception {
		Item item = createMockItem(1L, 10.0, 1);
		order.addItem(item);

		order.removeItem(item);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void removeOneItemWhenMoreRemainShouldKeepStatusUnconfirmed() throws Exception {
		Item item1 = createMockItem(1L, 10.0, 1);
		Item item2 = createMockItem(2L, 20.0, 2);
		order.addItem(item1);
		order.addItem(item2);

		order.removeItem(item1);

		assertEquals(1, order.getItems().size());
		assertFalse(order.getItems().contains(item1));
		assertTrue(order.getItems().contains(item2));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removeItemWithMatchingProductIdShouldRemoveExistingItem() throws Exception {
		Item existingItem = createMockItem(1L, 10.0, 2);
		Item sameProductItem = createMockItem(1L, 15.0, 1);
		order.addItem(existingItem);

		order.removeItem(sameProductItem);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void removeNonExistingItemFromEmptyOrderShouldThrowNonExistingItemException() {
		Item item = createMockItem(1L, 10.0, 1);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(item));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void removeNonExistingItemFromNonEmptyOrderShouldThrowNonExistingItemException() throws Exception {
		Item existingItem = createMockItem(1L, 10.0, 1);
		Item otherItem = createMockItem(2L, 10.0, 1);
		order.addItem(existingItem);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(otherItem));
		assertEquals(1, order.getItems().size());
		assertTrue(order.getItems().contains(existingItem));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void addItemAfterEmptyingOrderShouldSetStatusBackToUnconfirmed() throws Exception {
		Item item1 = createMockItem(1L, 10.0, 1);
		Item item2 = createMockItem(2L, 5.0, 2);
		order.addItem(item1);
		order.removeItem(item1);
		assertNull(order.getStatus());

		order.addItem(item2);

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

}
