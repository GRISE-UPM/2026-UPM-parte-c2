package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

	@Test
	void initializesEmptyAndUnconfirmedOnlyAfterFirstItem() throws Exception {
		assertEquals(0, order.getItems().size());
		assertNull(order.getStatus());

		order.addItem(item(1, 2, 10));

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void mergesItemsForSameProductAndKeepsHighestPrice() throws Exception {
		Item first = item(1, 2, 10);
		Item samePrice = item(1, 3, 10);
		Item second = item(1, 3, 12);
		Item third = item(1, 1, 8);

		order.addItem(first);
		order.addItem(samePrice);
		order.addItem(second);
		order.addItem(third);

		assertEquals(1, order.getItems().size());
		assertSame(first, order.getItems().get(0));
		assertEquals(9, first.getQuantity());
		assertEquals(12, first.getPrice());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void acceptsZeroPriceAndPositiveQuantity() throws Exception {
		Item freeItem = item(1, 1, 0);

		order.addItem(freeItem);

		assertEquals(1, order.getItems().size());
		assertSame(freeItem, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void rejectsInvalidItemsWithoutAddingThem() {
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 0, 10)));
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 1, -1)));
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 1, Double.NaN)));

		assertEquals(0, order.getItems().size());
		assertNull(order.getStatus());
	}

	@Test
	void rejectsInvalidItemsWithoutChangingAnExistingOrder() throws Exception {
		Item existing = item(1, 2, 10);
		order.addItem(existing);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 0, 20)));
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 1, -1)));

		assertEquals(1, order.getItems().size());
		assertSame(existing, order.getItems().get(0));
		assertEquals(2, existing.getQuantity());
		assertEquals(10, existing.getPrice());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void doesNotAllowAddingToPlacedOrder() {
		order.setStatus(Status.PLACED);

		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item(1, 1, 10)));
		assertEquals(0, order.getItems().size());
	}

	@Test
	void keepsOrderUnconfirmedWhenRemovingAnItemButOthersRemain() throws Exception {
		Item first = item(1, 1, 10);
		Item second = item(2, 1, 20);
		order.addItem(first);
		order.addItem(second);

		order.removeItem(first);

		assertEquals(1, order.getItems().size());
		assertSame(second, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	void removesItemsAndClearsStatusWhenOrderBecomesEmpty() throws Exception {
		Item first = item(1, 2, 10);
		order.addItem(first);

		order.removeItem(first);

		assertEquals(0, order.getItems().size());
		assertNull(order.getStatus());
	}

	@Test
	void rejectsRemovingAnItemThatDoesNotExist() {
		assertThrows(NonExistingItemException.class, () -> order.removeItem(item(1, 1, 10)));
	}

	private Item item(long productId, int quantity, double price) {
		return new TestItem(productId, quantity, price);
	}

	private static class TestItem implements Item {
		private final Product product;
		private int quantity;
		private double price;

		TestItem(long productId, int quantity, double price) {
			product = () -> productId;
			this.quantity = quantity;
			this.price = price;
		}

		@Override
		public Product getProduct() {
			return product;
		}

		@Override
		public int getQuantity() {
			return quantity;
		}

		@Override
		public void setQuantity(int quantity) {
			this.quantity = quantity;
		}

		@Override
		public double getPrice() {
			return price;
		}

		@Override
		public void setPrice(double price) {
			this.price = price;
		}
	}
}
