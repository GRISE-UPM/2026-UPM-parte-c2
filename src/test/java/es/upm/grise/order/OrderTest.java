package es.upm.grise.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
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
     * Auxiliar: crea un Item simulado con su Product (mismo id => mismo producto)
     */
    private Item item(long productId, int quantity, double price) {
        Product product = mock(Product.class);
        when(product.getId()).thenReturn(productId);

        Item item = mock(Item.class);
        when(item.getProduct()).thenReturn(product);
        when(item.getQuantity()).thenReturn(quantity);
        when(item.getPrice()).thenReturn(price);
        return item;
    }

    /*
     * Constructor
     */

    @Test
    void newOrderHasEmptyItemsAndNullStatus() {
        assertTrue(order.getItems().isEmpty());
        assertNull(order.getStatus());
    }

    /*
     * addItem: casos válidos
     */

    @Test
    void addItemAddsItemToList() throws Exception {
        Item item = item(1, 2, 10.0);

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        assertSame(item, order.getItems().get(0));
    }

    @Test
    void addFirstItemSetsStatusToUnconfirmed() throws Exception {
        order.addItem(item(1, 1, 5.0));

        assertEquals(Status.UNCONFIRMED, order.getStatus());
    }

    @Test
    void addSecondItemKeepsStatusUnconfirmed() throws Exception {
        order.addItem(item(1, 1, 5.0));
        order.addItem(item(2, 1, 5.0));

        assertEquals(Status.UNCONFIRMED, order.getStatus());
    }

    @Test
    void addItemWithPriceZeroIsAllowed() throws Exception {
        Item item = item(1, 1, 0.0);

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        assertEquals(Status.UNCONFIRMED, order.getStatus());
    }

    @Test
    void addItemsOfDifferentProductsAddsBoth() throws Exception {
        Item first = item(1, 1, 5.0);
        Item second = item(2, 3, 7.0);

        order.addItem(first);
        order.addItem(second);

        assertEquals(2, order.getItems().size());
        assertSame(first, order.getItems().get(0));
        assertSame(second, order.getItems().get(1));
        verify(first, never()).setQuantity(anyInt());
        verify(second, never()).setQuantity(anyInt());
    }

    /*
     * addItem: item ya existente
     */

    @Test
    void addExistingItemWithSamePriceIncrementsQuantity() throws Exception {
        Item existing = item(1, 2, 10.0);
        Item duplicate = item(1, 3, 10.0);
        order.addItem(existing);

        order.addItem(duplicate);

        assertEquals(1, order.getItems().size());
        assertSame(existing, order.getItems().get(0));
        verify(existing).setQuantity(5);
        verify(existing, never()).setPrice(anyDouble());
    }

    @Test
    void addExistingItemWithHigherPriceKeepsHigherPrice() throws Exception {
        Item existing = item(1, 2, 10.0);
        Item duplicate = item(1, 3, 12.5);
        order.addItem(existing);

        order.addItem(duplicate);

        assertEquals(1, order.getItems().size());
        verify(existing).setQuantity(5);
        verify(existing).setPrice(12.5);
    }

    @Test
    void addExistingItemWithLowerPriceKeepsExistingPrice() throws Exception {
        Item existing = item(1, 2, 10.0);
        Item duplicate = item(1, 3, 8.0);
        order.addItem(existing);

        order.addItem(duplicate);

        assertEquals(1, order.getItems().size());
        verify(existing).setQuantity(5);
        verify(existing, never()).setPrice(anyDouble());
    }

    @Test
    void addExistingItemDoesNotChangeStatus() throws Exception {
        order.addItem(item(1, 2, 10.0));

        order.addItem(item(1, 1, 10.0));

        assertEquals(Status.UNCONFIRMED, order.getStatus());
    }

    /*
     * addItem: casos erróneos
     */

    @Test
    void addItemWithNegativePriceThrowsIncorrectItemException() {
        Item item = item(1, 1, -0.01);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));

        assertTrue(order.getItems().isEmpty());
        assertNull(order.getStatus());
    }

    @Test
    void addItemWithZeroQuantityThrowsIncorrectItemException() {
        Item item = item(1, 0, 5.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));

        assertTrue(order.getItems().isEmpty());
        assertNull(order.getStatus());
    }

    @Test
    void addItemWithNegativeQuantityThrowsIncorrectItemException() {
        Item item = item(1, -1, 5.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));

        assertTrue(order.getItems().isEmpty());
        assertNull(order.getStatus());
    }

    @Test
    void addInvalidItemDoesNotModifyExistingItem() throws Exception {
        Item existing = item(1, 2, 10.0);
        order.addItem(existing);
        Item invalid = item(1, 0, 20.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(invalid));

        assertEquals(1, order.getItems().size());
        verify(existing, never()).setQuantity(anyInt());
        verify(existing, never()).setPrice(anyDouble());
    }

    @Test
    void addItemToPlacedOrderThrowsCannotAddItemsToPlacedOrderException() {
        order.setStatus(Status.PLACED);
        Item item = item(1, 1, 5.0);

        assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(item));

        assertTrue(order.getItems().isEmpty());
        assertEquals(Status.PLACED, order.getStatus());
    }

    @Test
    void addExistingItemToPlacedOrderDoesNotModifyIt() throws Exception {
        Item existing = item(1, 2, 10.0);
        order.addItem(existing);
        order.setStatus(Status.PLACED);
        Item duplicate = item(1, 3, 12.0);

        assertThrows(CannotAddItemsToPlacedOrderException.class, () -> order.addItem(duplicate));

        assertEquals(1, order.getItems().size());
        verify(existing, never()).setQuantity(anyInt());
        verify(existing, never()).setPrice(anyDouble());
    }

    /*
     * removeItem
     */

    @Test
    void removeItemRemovesItFromList() throws Exception {
        Item first = item(1, 1, 5.0);
        Item second = item(2, 1, 5.0);
        order.addItem(first);
        order.addItem(second);

        order.removeItem(first);

        assertEquals(1, order.getItems().size());
        assertSame(second, order.getItems().get(0));
    }

    @Test
    void removeItemKeepsStatusWhileItemsRemain() throws Exception {
        Item first = item(1, 1, 5.0);
        order.addItem(first);
        order.addItem(item(2, 1, 5.0));

        order.removeItem(first);

        assertEquals(Status.UNCONFIRMED, order.getStatus());
    }

    @Test
    void removeLastItemSetsStatusToNull() throws Exception {
        Item item = item(1, 1, 5.0);
        order.addItem(item);

        order.removeItem(item);

        assertTrue(order.getItems().isEmpty());
        assertNull(order.getStatus());
    }

    @Test
    void removeNonExistingItemThrowsNonExistingItemException() throws Exception {
        order.addItem(item(1, 1, 5.0));
        Item other = item(2, 1, 5.0);

        assertThrows(NonExistingItemException.class, () -> order.removeItem(other));

        assertEquals(1, order.getItems().size());
        assertEquals(Status.UNCONFIRMED, order.getStatus());
    }

    @Test
    void removeItemFromEmptyOrderThrowsNonExistingItemException() {
        Item item = item(1, 1, 5.0);

        assertThrows(NonExistingItemException.class, () -> order.removeItem(item));

        assertNull(order.getStatus());
    }

    @Test
    void addItemAfterEmptyingOrderSetsUnconfirmedAgain() throws Exception {
        Item item = item(1, 1, 5.0);
        order.addItem(item);
        order.removeItem(item);

        order.addItem(item(2, 1, 5.0));

        assertEquals(Status.UNCONFIRMED, order.getStatus());
        assertEquals(1, order.getItems().size());
    }

    /*
     * Getters y setters
     */

    @Test
    void setStatusUpdatesStatus() {
        order.setStatus(Status.PLACED);

        assertEquals(Status.PLACED, order.getStatus());
    }
}