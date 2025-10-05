package ru.aston.hometask.intensive1;
import java.util.logging.Logger;
import java.util.logging.Level;

public class MyHashMap<K, V> {
    private static final Logger logger = Logger.getLogger(MyHashMap.class.getName());

    private static final int DEFAULT_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private Node<K, V>[] table;
    private int size;
    private final float loadFactor;
    private int threshold;

    public MyHashMap() {
        this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
        logger.log(Level.INFO, "Создан новый MyHashMap с емкостью по умолчанию: {0}", DEFAULT_CAPACITY);
    }

    public MyHashMap(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
        logger.log(Level.INFO, "Создан новый MyHashMap с емкостью: {0}", initialCapacity);
    }

    @SuppressWarnings("unchecked")
    public MyHashMap(int initialCapacity, float loadFactor) {
        if (initialCapacity <= 0) {
            String errorMsg = "Неверная начальная емкость: " + initialCapacity;
            logger.log(Level.SEVERE, errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        if (loadFactor <= 0 || Float.isNaN(loadFactor)) {
            String errorMsg = "Неверный коэффициент загрузки: " + loadFactor;
            logger.log(Level.SEVERE, errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }

        this.loadFactor = loadFactor;
        this.table = (Node<K, V>[]) new Node[initialCapacity];
        this.threshold = (int)(initialCapacity * loadFactor);

        logger.log(Level.INFO, "Создан новый MyHashMap [емкость: {0}, коэффициент загрузки: {1}, порог: {2}]",
                new Object[]{initialCapacity, loadFactor, threshold});
    }

    private static class Node<K, V> {
        final K key;
        V value;
        Node<K, V> next;
        final int hash;

        Node(int hash, K key, V value, Node<K, V> next) {
            this.hash = hash;
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    public V put(K key, V value) {
        logger.log(Level.FINE, "Вызов put для ключа: {0} со значением: {1}",
                new Object[]{key, value});

        V result = putVal(hash(key), key, value);

        if (result == null) {
            logger.log(Level.FINE, "Добавлена новая запись: {0}={1}", new Object[]{key, value});
        } else {
            logger.log(Level.FINE, "Обновлено значение для ключа: {0}, старое значение: {1}, новое значение: {2}",
                    new Object[]{key, result, value});
        }

        return result;
    }

    private V putVal(int hash, K key, V value) {
        if (table == null || table.length == 0) {
            logger.log(Level.FINE, "Таблица пуста, выполняется resize");
            resize();
        }

        int index = (table.length - 1) & hash;
        Node<K, V> first = table[index];

        for (Node<K, V> node = first; node != null; node = node.next) {
            if (node.hash == hash &&
                    (node.key == key || (key != null && key.equals(node.key)))) {
                V oldValue = node.value;
                node.value = value;
                return oldValue;
            }
        }

        table[index] = new Node<>(hash, key, value, first);
        logger.log(Level.FINER, "Добавлен новый узел в индекс: {0}, хеш: {1}", new Object[]{index, hash});

        if (++size > threshold) {
            logger.log(Level.INFO, "Достигнут порог размера ({0}), выполняется resize", threshold);
            resize();
        }

        return null;
    }

    public V get(K key) {
        logger.log(Level.FINE, "Вызов get для ключа: {0}", key);

        Node<K, V> node = getNode(hash(key), key);
        V result = node == null ? null : node.value;

        if (result == null) {
            logger.log(Level.FINE, "Ключ не найден: {0}", key);
        } else {
            logger.log(Level.FINE, "Найдено значение: {0} для ключа: {1}", new Object[]{result, key});
        }

        return result;
    }

    private Node<K, V> getNode(int hash, K key) {
        if (table == null || table.length == 0) {
            return null;
        }

        int index = (table.length - 1) & hash;
        Node<K, V> node = table[index];

        while (node != null) {
            if (node.hash == hash &&
                    (node.key == key || (key != null && key.equals(node.key)))) {
                return node;
            }
            node = node.next;
        }

        return null;
    }

    public V remove(K key) {
        logger.log(Level.FINE, "Вызов remove для ключа: {0}", key);

        Node<K, V> node = removeNode(hash(key), key);
        V result = node == null ? null : node.value;

        if (result == null) {
            logger.log(Level.FINE, "Ключ для удаления не найден: {0}", key);
        } else {
            logger.log(Level.FINE, "Удалена запись: {0}={1}", new Object[]{key, result});
        }

        return result;
    }

    private Node<K, V> removeNode(int hash, K key) {
        if (table == null || table.length == 0) {
            return null;
        }

        int index = (table.length - 1) & hash;
        Node<K, V> node = table[index];
        Node<K, V> prev = null;

        while (node != null) {
            if (node.hash == hash &&
                    (node.key == key || (key != null && key.equals(node.key)))) {

                if (prev == null) {
                    table[index] = node.next;
                    logger.log(Level.FINER, "Удален первый узел из цепочки индекса: {0}", index);
                } else {
                    prev.next = node.next;
                    logger.log(Level.FINER, "Удален узел из середины цепочки индекса: {0}", index);
                }

                size--;
                return node;
            }
            prev = node;
            node = node.next;
        }

        return null;
    }

    public boolean containsKey(K key) {
        boolean result = getNode(hash(key), key) != null;
        logger.log(Level.FINE, "containsKey({0}) = {1}", new Object[]{key, result});
        return result;
    }

    public int size() {
        logger.log(Level.FINER, "Вызов size(), текущий размер: {0}", size);
        return size;
    }

    public boolean isEmpty() {
        boolean result = size == 0;
        logger.log(Level.FINER, "Вызов isEmpty() = {0}", result);
        return result;
    }

    public void clear() {
        logger.log(Level.INFO, "Вызов clear(), текущий размер: {0}", size);

        if (table != null && size > 0) {
            for (int i = 0; i < table.length; i++) {
                table[i] = null;
            }
            size = 0;
            logger.log(Level.INFO, "Таблица очищена");
        }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] oldTable = table;
        int oldCapacity = (oldTable == null) ? 0 : oldTable.length;
        int newCapacity;
        int newThreshold;

        if (oldCapacity == 0) {
            newCapacity = DEFAULT_CAPACITY;
            newThreshold = (int)(DEFAULT_CAPACITY * loadFactor);
            logger.log(Level.INFO, "Инициализация таблицы с емкостью: {0}", newCapacity);
        } else {
            newCapacity = oldCapacity << 1;
            newThreshold = (int)(newCapacity * loadFactor);
            logger.log(Level.INFO, "Увеличение таблицы с {0} до {1}", new Object[]{oldCapacity, newCapacity});
        }

        Node<K, V>[] newTable = (Node<K, V>[]) new Node[newCapacity];
        table = newTable;
        threshold = newThreshold;

        if (oldTable != null) {
            int transferred = 0;
            for (int i = 0; i < oldCapacity; i++) {
                Node<K, V> node = oldTable[i];
                while (node != null) {
                    Node<K, V> next = node.next;
                    int index = (newCapacity - 1) & node.hash;
                    node.next = newTable[index];
                    newTable[index] = node;
                    node = next;
                    transferred++;
                }
            }
            logger.log(Level.FINE, "Перехэшировано {0} элементов", transferred);
        }
    }

    private int hash(K key) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;

        for (Node<K, V> node : table) {
            while (node != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(node.key).append("=").append(node.value);
                first = false;
                node = node.next;
            }
        }

        sb.append("}");
        return sb.toString();
    }
}
