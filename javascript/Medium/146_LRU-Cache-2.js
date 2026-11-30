class Node {
    constructor(key, value) {
        this.key = key;
        this.value = value;
        this.next = null;
        this.prev = null;
    }
}

class LRUCache {
    constructor(size = 5) {
        this.size = size;
        this.currentSize = 0;
        this.addressDatamap = {};
        this.head = null;
        this.tail = null;
    }

    get(key) {
        if (this.addressDatamap[key]) {
            const value = this.addressDatamap[key].value;
            this.put(key, value);
            console.log("\nGet value: " + value);
            return value;
        }
        console.log("\nGet value: -1");
        return -1;
    }

    put(key, value) {
        if (this.addressDatamap[key]) {
            const node = this.addressDatamap[key];
            node.value = value;
            if (node === this.head) {
                return;
            }
            if (node === this.tail) {
                this.tail = node.prev;
                this.tail.next = null;
            } else {
                node.prev.next = node.next;
                node.next.prev = node.prev;
            }
            this.head.prev = node;
            node.next = this.head;
            node.prev = null;
            this.head = node;
            this.addressDatamap[key] = node;
        }
        else {
            if (this.currentSize >= this.size) {
                if (this.tail) {
                    const tailKey = this.tail.key;
                    delete this.addressDatamap[tailKey];
                    this.tail = this.tail.prev;
                    if (this.tail) this.tail.next = null;
                }
            }
            if (this.head === null) {
                this.head = new Node(key, value);
                this.tail = this.head;
                this.addressDatamap[key] = this.head;
            } else {
                const newNode = new Node(key, value);
                newNode.next = this.head;
                this.head.prev = newNode;
                this.head = newNode;
                this.addressDatamap[key] = newNode;
            }
            this.currentSize++;
        }
    }
}

const size = 5;
const cache = new LRUCache(size);

cache.get(4);
cache.put(1, 10);
cache.put(2, 20);
cache.put(3, 30);
cache.put(4, 40);
cache.put(5, 50);
cache.put(6, 60);
cache.get(4);

// cache.put(1, 5);
// cache.put(1, 0);
cache.get(0);