package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

class OrderTest {

	@Test
	public void smokeTest() {
	}

	@Test
	public void newOrderHasNoItemsAndNullStatus() {
		Order order = new Order();

		assertEquals(0, order.getItems().size());
		assertEquals(null, order.getStatus());
	}

	@Test
	public void addItemChangesStatusToUnconfirmed() throws Exception {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(2);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void addItemWithNegativePriceThrowsException() {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(-1.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(1);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
	}

	@Test
	public void addItemWithZeroQuantityThrowsException() {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(0);

		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
	}

	@Test
	public void cannotAddItemToPlacedOrder() throws Exception {
		Order order = new Order();
		order.setStatus(Status.PLACED);

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(1);

		assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item));
	}

	@Test
	public void addSameProductIncreasesQuantity() throws Exception {
		Order order = new Order();

		Product product = org.mockito.Mockito.mock(Product.class);
		org.mockito.Mockito.when(product.getId()).thenReturn(1L);

		Item item1 = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item1.getProduct()).thenReturn(product);
		org.mockito.Mockito.when(item1.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item1.getQuantity()).thenReturn(2);

		Item item2 = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item2.getProduct()).thenReturn(product);
		org.mockito.Mockito.when(item2.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item2.getQuantity()).thenReturn(3);

		order.addItem(item1);
		order.addItem(item2);

		assertEquals(1, order.getItems().size());
		org.mockito.Mockito.verify(item1).setQuantity(5);
	}

	@Test
	public void addSameProductKeepsHigherPrice() throws Exception {
		Order order = new Order();

		Product product = org.mockito.Mockito.mock(Product.class);
		org.mockito.Mockito.when(product.getId()).thenReturn(1L);

		Item item1 = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item1.getProduct()).thenReturn(product);
		org.mockito.Mockito.when(item1.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item1.getQuantity()).thenReturn(2);

		Item item2 = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item2.getProduct()).thenReturn(product);
		org.mockito.Mockito.when(item2.getPrice()).thenReturn(15.0);
		org.mockito.Mockito.when(item2.getQuantity()).thenReturn(3);

		order.addItem(item1);
		order.addItem(item2);

		assertEquals(1, order.getItems().size());
		org.mockito.Mockito.verify(item1).setQuantity(5);
		org.mockito.Mockito.verify(item1).setPrice(15.0);
	}

	@Test
	public void removeExistingItem() throws Exception {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(1);

		order.addItem(item);
		order.removeItem(item);

		assertEquals(0, order.getItems().size());
		assertEquals(null, order.getStatus());
	}

	@Test
	public void removeNonExistingItemThrowsException() {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);

		assertThrows(NonExistingItemException.class, () -> order.removeItem(item));
	}

	@Test
	public void removeItemFromOrderWithOtherItemsKeepsUnconfirmedStatus() throws Exception {
		Order order = new Order();

		Item item1 = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item1.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item1.getQuantity()).thenReturn(1);

		Item item2 = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item2.getPrice()).thenReturn(20.0);
		org.mockito.Mockito.when(item2.getQuantity()).thenReturn(1);

		order.addItem(item1);
		order.addItem(item2);

		order.removeItem(item1);

		assertEquals(1, order.getItems().size());
		assertEquals(Status.UNCONFIRMED, order.getStatus());
	}

	@Test
	public void canAddItemWithPriceZero() throws Exception {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(0.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(1);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
	}

	@Test
	public void canAddItemWithQuantityOne() throws Exception {
		Order order = new Order();

		Item item = org.mockito.Mockito.mock(Item.class);
		org.mockito.Mockito.when(item.getPrice()).thenReturn(10.0);
		org.mockito.Mockito.when(item.getQuantity()).thenReturn(1);

		order.addItem(item);

		assertEquals(1, order.getItems().size());
	}
}