package es.upm.grise.order;

public interface Item {

	Product getProduct();

	int getQuantity();

	void setQuantity(int quantity);

	double getPrice();

	void setPrice(double price);
}
