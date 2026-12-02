package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.doubleThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

class OrderTest {

	private final Order order = new Order();

	@Test
	void newOrderIsEmptyAndHasNoStatus() {
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void firstItemCanBeFreeAndMakesOrderUnconfirmed() throws Exception {
		Item freeItem = item(1, 1, 0.0);

		order.addItem(freeItem);

		assertEquals(List.of(freeItem), order.getItems());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void distinctProductIdsKeepSeparateLinesAtTheSamePrice() throws Exception {
		Item first = item(1, 2, 10.0);
		Item second = item(2, 2, 10.0);

		order.addItem(first);
		order.addItem(second);

		assertEquals(2, order.getItems().size());
		assertTrue(order.getItems().containsAll(List.of(first, second)));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void placedOrderRejectsAnAdditionalItem() throws Exception {
		Item existing = item(1, 2, 10.0);
		order.addItem(existing);
		order.setStatus(Status.PLACED);

		assertThrows(CannotAddItemsToPlacedOrderException.class,
				() -> order.addItem(item(2, 1, 12.0)));
		assertEquals(List.of(existing), order.getItems());
		assertEquals(Status.PLACED, order.getStatus());
	}

	@Test
	void negativePriceIsRejected() {
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 1, -0.01)));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void nanPriceIsRejected() {
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 1, Double.NaN)));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void zeroOrNegativeQuantityIsRejected() {
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 0, 10.0)));
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, -1, 10.0)));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void sameProductAndPriceIncreaseTheExistingQuantity() throws Exception {
		double price = 10.0;
		Item existing = item(1, 2, price);
		order.addItem(existing);

		order.addItem(item(1, 3, price));

		assertEquals(List.of(existing), order.getItems());
		verify(existing).setQuantity(5);
		verify(existing, never()).setPrice(doubleThat(updatedPrice -> updatedPrice != price));
	}

	@Test
	void sameProductAtAHigherPriceUpdatesTheExistingQuantityAndPrice() throws Exception {
		Item existing = item(1, 2, 10.0);
		order.addItem(existing);

		order.addItem(item(1, 3, 12.0));

		assertEquals(List.of(existing), order.getItems());
		verify(existing).setQuantity(5);
		verify(existing).setPrice(12.0);
	}

	@Test
	void sameProductAtALowerPriceKeepsTheOriginalPrice() throws Exception {
		double originalPrice = 10.0;
		Item existing = item(1, 2, originalPrice);
		order.addItem(existing);

		order.addItem(item(1, 3, 8.0));

		assertEquals(List.of(existing), order.getItems());
		verify(existing).setQuantity(5);
		verify(existing, never()).setPrice(doubleThat(price -> price != originalPrice));
	}

	@Test
	void removingByProductIdKeepsTheOtherLineAndUnconfirmedStatus() throws Exception {
		Item other = item(2, 3, 9.0);
		order.addItem(other);
		order.addItem(item(1, 2, 10.0));

		order.removeItem(item(1, 1, 8.0));

		assertEquals(List.of(other), order.getItems());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removingAnUnknownProductKeepsTheExistingOrder() throws Exception {
		Item existing = item(1, 2, 10.0);
		order.addItem(existing);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(item(2, 2, 10.0)));
		assertEquals(List.of(existing), order.getItems());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removingFromAnEmptyOrderFails() {
		assertThrows(NonExistingItemException.class, () -> order.removeItem(item(1, 1, 10.0)));
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void removingTheLastItemClearsTheUnconfirmedStatus() throws Exception {
		Item onlyItem = item(1, 2, 10.0);
		order.addItem(onlyItem);

		order.removeItem(onlyItem);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	void placedOrderAllowsRemovalsAndClearsItsStatusWhenEmptied() throws Exception {
		Item first = item(1, 1, 10.0);
		Item last = item(2, 1, 12.0);
		order.addItem(first);
		order.addItem(last);
		order.setStatus(Status.PLACED);

		order.removeItem(first);

		assertEquals(List.of(last), order.getItems());
		assertEquals(Status.PLACED, order.getStatus());

		order.removeItem(last);

		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	private static Item item(long productId, int quantity, double price) {
		Item item = mock(Item.class);
		when(item.getProduct()).thenReturn(() -> productId);
		when(item.getQuantity()).thenReturn(quantity);
		when(item.getPrice()).thenReturn(price);
		return item;
	}
}
