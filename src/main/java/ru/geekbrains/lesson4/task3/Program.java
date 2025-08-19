package ru.geekbrains.lesson4.task3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

public class Program {

/** домашняя работа4
 * Разработать контракты и компоненты системы "Покупка онлайн билетов на автобус в час пик".
 *
 * 1.  Предусловия.
 * 2.  Постусловия.
 * 3.  Инвариант.
 * 4.  Определить абстрактные и конкретные классы.
 * 5.  Определить интерфейсы.
 * 6.  Реализовать наследование.
 * 7.  Выявить компоненты.
 * 8.  Разработать Диаграмму компонент использую нотацию UML 2.0. Общая без деталей.
 */
    public static void main(String[] args) {

        Core core = new Core();//инициализирую ядро
        MobileApp mobileApp = new MobileApp(core.getTicketProvider(), core.getCustomerProvider());//подключаю мобприлож к провайдерам через шлюзы
        BusStation busStation = new BusStation(core.getTicketProvider());//васстейшн только с чеком связан, не с покупателем

        if (mobileApp.buyTicket("11000000221")){
            System.out.println("Клиент успешно купил билет.");
            mobileApp.searchTicket(new Date());
            /*Collection<Ticket> tickets = mobileApp.getTickets();
            if (busStation.checkTicket(tickets.stream().findFirst().get().getQrcode())){
                System.out.println("Клиент успешно прошел в автобус.");
            }*/
        }


    }

}
//ядро приложения, запускаем наш сервис
class Core{

    private final CustomerProvider customerProvider;
    private final TicketProvider ticketProvider;
    private final PaymentProvider paymentProvider;
    private final Database database;
// и связи
    public Core(){
        database = new Database();
        customerProvider = new CustomerProvider(database);
        paymentProvider = new PaymentProvider();
        ticketProvider = new TicketProvider(database, paymentProvider);
    }

    public TicketProvider getTicketProvider() {
        return ticketProvider;
    }

    public CustomerProvider getCustomerProvider() {
        return customerProvider;
    }

}


/**
 * Покупатель
 */
class Customer{

    private static int counter;

    private final int id;

    private Collection<Ticket> tickets;

    {
        id = ++counter; // уник номер покупателю присвоить
    }

    public Collection<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(Collection<Ticket> tickets) {
        this.tickets = tickets;
    }

    public int getId() {
        return id;
    }

}

/**
 * Билет
 */
class Ticket{

    private int id;

    private int customerId;

    private Date date;

    private String qrcode;

    private boolean enable = true; //билет валиден

    public void setEnable(boolean enable) {
        this.enable = enable; //не действителен билет если прошел по нему
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public Date getDate() {
        return date;
    }

    public String getQrcode() {
        return qrcode;
    }

    public boolean isEnable() {
        return enable;
    }
}


/**
 * База данных
 */
class Database{

    private static int counter;
    private Collection<Ticket> tickets = new ArrayList<>();//колекция билетов, которые связаны с нашими покупателями
    private Collection<Customer> customers = new ArrayList<>();//коллекция покупателей(вы в базе данных
//создаем тестовые билеты
    public Database() {
        tickets.add(new Ticket());
        tickets.add(new Ticket());
        tickets.add(new Ticket());
    }
// и есть методы кот могут вернуть коллкцию билетов и покупателей:
    public Collection<Ticket> getTickets() {

        return tickets;
    }

    public Collection<Customer> getCustomers() {
        return customers;
    }

    /**
     * Получить актуальную стоимость билета
     * @return
     */
    public double getTicketAmount(){
        return 45;
    }

    /**
     * Получить идентификатор заявки на покупку билета
     * @return
     */
    public int createTicketOrder(int clientId){
        return ++counter;
    }

}
//это провайдер у кого покупаем билеты:
class PaymentProvider{

    public boolean buyTicket(int orderId, String cardNo, double amount){
        //TODO: Обращение к платежному шлюзу, попытка выполнить списание средств ...
        return true;
    }

}

/**
 * Мобильное приложение
 */
class MobileApp{

    private final Customer customer;
    private final TicketProvider ticketProvider;
    private final CustomerProvider customerProvider;


    public MobileApp(TicketProvider ticketProvider, CustomerProvider customerProvider) {
        this.ticketProvider = ticketProvider;//есть тикет и покупателя провайдеры
        this.customerProvider = customerProvider;
        customer = customerProvider.getCustomer("<login>", "<password>");//авторизация

    }

    public Collection<Ticket> getTickets(){
        return customer.getTickets();
    }

    public void searchTicket(Date date){
        customer.setTickets(ticketProvider.searchTicket(customer.getId(), new Date()));
    }

    public boolean buyTicket(String cardNo){
        return ticketProvider.buyTicket(customer.getId(), cardNo);
    }

}

class TicketProvider{

    private final Database database;
    private final PaymentProvider paymentProvider;//тикетпровайдер (и кастомерпров?) зависит от paymentProvider

    public TicketProvider(Database database, PaymentProvider paymentProvider){
        this.database = database;
        this.paymentProvider = paymentProvider;
    }
    /**
     * Метод для поиска билетов по заданным параметрам.
     *
     * @param clientId Идентификатор клиента.
     * @param date     Дата, на которую искать билеты.
     * @return Коллекция найденных билетов.
     */
    //метод найти билет по номеру клиенту и дате
    public Collection<Ticket> searchTicket(int clientId, Date date){

        Collection<Ticket> tickets = new ArrayList<>();
        for (Ticket ticket: database.getTickets()) {
            if (ticket.getCustomerId() == clientId && ticket.getDate().equals(date))
                tickets.add(ticket);
        }
        return tickets;

    }
    /**
     * Метод для покупки билета с использованием номера карты.
     *
     * @param clientId Идентификатор клиента.
     * @param cardNo   Номер кредитной карты для оплаты.
     * @return true, если покупка прошла успешно, в противном случае - false.
     */
    //метод - купить билет
    public boolean buyTicket(int clientId, String cardNo){

        int orderId = database.createTicketOrder(clientId);
        double amount = database.getTicketAmount();//создаем новую покупку
        return paymentProvider.buyTicket(orderId,  cardNo, amount);

    }
    /**
     * Метод для проверки билета с использованием QR-кода.
     *
     * @param qrcode QR-код билета.
     * @return true, если билет действителен, в противном случае - false.
     */
    //проверка кюаркода, зарегистрировали билет
    public boolean checkTicket(String qrcode){
        for (Ticket ticket: database.getTickets()) {
            if (ticket.getQrcode().equals(qrcode)){
                ticket.setEnable(false);
                // Save database ...
                return true;
            }
        }
        return false;
    }


}

class CustomerProvider{

    private Database database;

    public CustomerProvider(Database database) {
        this.database = database;
    }

    public Customer getCustomer(String login, String password){
        return new Customer();
    }

}

/**
 * Автобусная станция
 */
class BusStation{

    private final TicketProvider ticketProvider;

    public BusStation(TicketProvider ticketProvider){
        this.ticketProvider = ticketProvider;//обращение басстейшен к тикетпровайдеру
    }

    public boolean checkTicket(String qrCode){
        return ticketProvider.checkTicket(qrCode);
    }

}


