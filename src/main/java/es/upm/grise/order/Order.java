package es.upm.grise.order;

import java.util.ArrayList;

import es.upm.grise.order.exceptions.CannotAddItemsToPlacedOrderException;
import es.upm.grise.order.exceptions.IncorrectItemException;
import es.upm.grise.order.exceptions.NonExistingItemException;

public class Order {

    private ArrayList<Item> items;
    private Status status;

    /*
     * Constructor
     */

    public Order() {
        this.items = new ArrayList<>();
        this.status = null;
    }

    /*
     * Method to code/test
     */

    public void addItem(Item item) throws IncorrectItemException, CannotAddItemsToPlacedOrderException {

        if (status == Status.PLACED) {
            throw new CannotAddItemsToPlacedOrderException();
        }

        if (item.getPrice() < 0) {
            throw new IncorrectItemException();
        }

        if (item.getQuantity() <= 0) {
            throw new IncorrectItemException();
        }

        Item existing = findByProduct(item);

        if (existing != null) {
            // El item ya existe: se incrementa la cantidad y se conserva el precio más alto
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
            if (item.getPrice() > existing.getPrice()) {
                existing.setPrice(item.getPrice());
            }
        } else {
            items.add(item);
        }

        if (status == null) {
            status = Status.UNCONFIRMED;
        }
    }

    /*
     * Method to code/test
     */

    public void removeItem(Item item) throws NonExistingItemException {

        if (!items.remove(item)) {
            throw new NonExistingItemException();
        }

        if (items.isEmpty()) {
            status = null;
        }
    }

    /*
     * Others getters and setters
     */

    public ArrayList<Item> getItems() {
        return items;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /*
     * Busca en la lista un item del mismo producto (mismo id)
     */

    private Item findByProduct(Item item) {
        long id = item.getProduct().getId();
        for (Item existing : items) {
            if (existing.getProduct().getId() == id) {
                return existing;
            }
        }
        return null;
    }

}