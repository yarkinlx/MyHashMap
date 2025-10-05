package ru.aston.hometask.intensive1;
import java.util.logging.Level;
import java.util.logging.Logger;


public class Runner {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger(MyHashMap.class.getName());
        logger.setLevel(Level.INFO);

        MyHashMap<String, Integer> map = new MyHashMap<>();

        map.put("один", 1);
        map.put("два", 2);
        map.put("три", 3);

        System.out.println("Текущее состояние: " + map);

        map.get("два");
        map.get("четыре");

        map.remove("два");

        System.out.println("После удаления: " + map);

        map.containsKey("один");
        map.containsKey("два");

        map.clear();
    }
}
