package es.upm.grise.order;

import java.util.ArrayList;

public class Order {

	private ArrayList<Item> items;
	private Status status;

	/*
	 * Constructor
	 */

	public Order() {}

	/*
	 * Method to code/test
	 */

	public void addItem(Item item) {}

	/*
	 * Method to code/test
	 */

	public void removeItem(Item item) {}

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

}
