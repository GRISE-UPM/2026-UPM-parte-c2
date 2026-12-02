package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

class OrderTest {

	private Item item(long productId, int quantity, double price) {
		Product product = mock(Product.class);
		when(product.getId()).thenReturn(productId);
		Item item = mock(Item.class);
		when(item.getProduct()).thenReturn(product);
		when(item.getQuantity()).thenReturn(quantity);
		when(item.getPrice()).thenReturn(price);
		return item;
	}

	@Test
	public void constructorStartsWithEmptyItemsAndNullStatus() {
		Order order = new Order();
		assertNotNull(order.getItems());
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void firstItemSetsStatusUnconfirmed() throws Exception {
		Order order = new Order();
		Item item = item(1, 2, 10.0);
		order.addItem(item);
		assertEquals(1, order.getItems().size());
		assertSame(item, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void addItemToPlacedOrderThrows() throws Exception {
		Order order = new Order();
		order.addItem(item(1, 1, 5.0));
		order.setStatus(Status.PLACED);
		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item(2, 1, 5.0)));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void negativePriceThrowsIncorrectItem() {
		Order order = new Order();
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 1, -0.01)));
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	public void zeroPriceIsAccepted() throws Exception {
		Order order = new Order();
		order.addItem(item(1, 1, 0.0));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void zeroOrNegativeQuantityThrowsIncorrectItem() {
		Order order = new Order();
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, 0, 5.0)));
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(1, -1, 5.0)));
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	public void sameProductSamePriceIncreasesQuantity() throws Exception {
		Order order = new Order();
		Item first = item(1, 2, 10.0);
		order.addItem(first);
		order.addItem(item(1, 3, 10.0));
		assertEquals(1, order.getItems().size());
		verify(first).setQuantity(5);
		verify(first, never()).setPrice(anyDouble());
	}

	@Test
	public void sameProductHigherPriceKeepsHighestPrice() throws Exception {
		Order order = new Order();
		Item first = item(1, 2, 10.0);
		order.addItem(first);
		order.addItem(item(1, 1, 15.0));
		assertEquals(1, order.getItems().size());
		verify(first).setQuantity(3);
		verify(first).setPrice(15.0);
	}

	@Test
	public void sameProductLowerPriceKeepsExistingPrice() throws Exception {
		Order order = new Order();
		Item first = item(1, 2, 10.0);
		order.addItem(first);
		order.addItem(item(1, 1, 7.0));
		assertEquals(1, order.getItems().size());
		verify(first).setQuantity(3);
		verify(first, never()).setPrice(anyDouble());
	}

	@Test
	public void differentProductsAreAddedSeparately() throws Exception {
		Order order = new Order();
		order.addItem(item(1, 1, 5.0));
		order.addItem(item(2, 1, 5.0));
		assertEquals(2, order.getItems().size());
	}

	@Test
	public void failedAddLeavesItemsUnchanged() throws Exception {
		Order order = new Order();
		order.addItem(item(1, 1, 5.0));
		assertThrows(IncorrectItemException.class, () -> order.addItem(item(2, 0, 5.0)));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void removeExistingItemKeepsStatusWhenItemsRemain() throws Exception {
		Order order = new Order();
		Item first = item(1, 1, 5.0);
		Item second = item(2, 1, 5.0);
		order.addItem(first);
		order.addItem(second);
		order.removeItem(first);
		assertEquals(1, order.getItems().size());
		assertSame(second, order.getItems().get(0));
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void removingLastItemSetsStatusNull() throws Exception {
		Order order = new Order();
		Item item = item(1, 1, 5.0);
		order.addItem(item);
		order.removeItem(item);
		assertTrue(order.getItems().isEmpty());
		assertNull(order.getStatus());
	}

	@Test
	public void removeNonExistingItemThrows() throws Exception {
		Order order = new Order();
		order.addItem(item(1, 1, 5.0));
		assertThrows(NonExistingItemException.class, () -> order.removeItem(item(9, 1, 5.0)));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void removeFromEmptyOrderThrows() {
		Order order = new Order();
		assertThrows(NonExistingItemException.class, () -> order.removeItem(item(1, 1, 5.0)));
	}

	@Test
	public void removeMatchesItemByProductId() throws Exception {
		Order order = new Order();
		order.addItem(item(1, 1, 5.0));
		order.removeItem(item(1, 4, 9.0));
		assertTrue(order.getItems().isEmpty());
	}

}
