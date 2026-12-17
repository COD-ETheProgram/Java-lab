import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

class RedBlackTree {
    private enum Color {
        RED, BLACK
    }

    private static final class Node {
        int key;
        Color color;
        Node left;
        Node right;
        Node parent;

        Node(int key, Color color, Node nil) {
            this.key = key;
            this.color = color;
            this.left = nil;
            this.right = nil;
            this.parent = nil;
        }
    }

    private final Node nil;
    private Node root;

    public RedBlackTree() {
        this.nil = new Node(0, Color.BLACK, null);
        this.nil.left = this.nil;
        this.nil.right = this.nil;
        this.nil.parent = this.nil;
        this.root = this.nil;
    }

    public boolean insert(int key) {
        Node parent = nil;
        Node current = root;

        while (current != nil) {
            parent = current;
            if (key == current.key) {
                return false;
            }
            current = (key < current.key) ? current.left : current.right;
        }

        Node node = new Node(key, Color.RED, nil);
        node.parent = parent;

        if (parent == nil) {
            root = node;
        } else if (key < parent.key) {
            parent.left = node;
        } else {
            parent.right = node;
        }

        fixInsert(node);
        return true;
    }

    public boolean delete(int key) {
        Node target = searchNode(key);
        if (target == nil) {
            return false;
        }

        Node y = target;
        Color yOriginalColor = y.color;
        Node x;

        if (target.left == nil) {
            x = target.right;
            transplant(target, target.right);
        } else if (target.right == nil) {
            x = target.left;
            transplant(target, target.left);
        } else {
            y = minimum(target.right);
            yOriginalColor = y.color;
            x = y.right;

            if (y.parent == target) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = target.right;
                y.right.parent = y;
            }

            transplant(target, y);
            y.left = target.left;
            y.left.parent = y;
            y.color = target.color;
        }

        if (yOriginalColor == Color.BLACK) {
            fixDelete(x);
        }
        return true;
    }

    public void printInOrder() {
        if (root == nil) {
            System.out.println("(порожнє)");
            return;
        }
        inOrderHelper(root);
        System.out.println();
    }

    public void printPreOrder() {
        if (root == nil) {
            System.out.println("(порожнє)");
            return;
        }
        preOrderHelper(root);
        System.out.println();
    }

    public void printPostOrder() {
        if (root == nil) {
            System.out.println("(порожнє)");
            return;
        }
        postOrderHelper(root);
        System.out.println();
    }

    public void printTree() {
        if (root == nil) {
            System.out.println("(дерево порожнє)");
            return;
        }
        printTreeHelper(root, "", true);
    }

    private Node searchNode(int key) {
        Node current = root;
        while (current != nil && key != current.key) {
            current = (key < current.key) ? current.left : current.right;
        }
        return current;
    }

    private Node minimum(Node node) {
        while (node.left != nil) {
            node = node.left;
        }
        return node;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private void leftRotate(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rightRotate(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != nil) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == nil) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    private void fixInsert(Node z) {
        while (z.parent.color == Color.RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        leftRotate(z);
                    }
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rightRotate(z.parent.parent);
                }
            } else {
                Node uncle = z.parent.parent.left;
                if (uncle.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rightRotate(z);
                    }
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    leftRotate(z.parent.parent);
                }
            }
        }
        root.color = Color.BLACK;
    }

    private void fixDelete(Node x) {
        while (x != root && x.color == Color.BLACK) {
            if (x == x.parent.left) {
                Node sibling = x.parent.right;
                if (sibling.color == Color.RED) {
                    sibling.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    leftRotate(x.parent);
                    sibling = x.parent.right;
                }
                if (sibling.left.color == Color.BLACK && sibling.right.color == Color.BLACK) {
                    sibling.color = Color.RED;
                    x = x.parent;
                } else {
                    if (sibling.right.color == Color.BLACK) {
                        sibling.left.color = Color.BLACK;
                        sibling.color = Color.RED;
                        rightRotate(sibling);
                        sibling = x.parent.right;
                    }
                    sibling.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    sibling.right.color = Color.BLACK;
                    leftRotate(x.parent);
                    x = root;
                }
            } else {
                Node sibling = x.parent.left;
                if (sibling.color == Color.RED) {
                    sibling.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rightRotate(x.parent);
                    sibling = x.parent.left;
                }
                if (sibling.right.color == Color.BLACK && sibling.left.color == Color.BLACK) {
                    sibling.color = Color.RED;
                    x = x.parent;
                } else {
                    if (sibling.left.color == Color.BLACK) {
                        sibling.right.color = Color.BLACK;
                        sibling.color = Color.RED;
                        leftRotate(sibling);
                        sibling = x.parent.left;
                    }
                    sibling.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    sibling.left.color = Color.BLACK;
                    rightRotate(x.parent);
                    x = root;
                }
            }
        }
        x.color = Color.BLACK;
    }

        private void inOrderHelper(Node node) {
        if (node == nil) {
            return;
        }
        inOrderHelper(node.left);
        System.out.print(formatNode(node) + " ");
        inOrderHelper(node.right);
    }

    private void preOrderHelper(Node node) {
        if (node == nil) {
            return;
        }
        System.out.print(formatNode(node) + " ");
        preOrderHelper(node.left);
        preOrderHelper(node.right);
    }

    private void postOrderHelper(Node node) {
        if (node == nil) {
            return;
        }
        postOrderHelper(node.left);
        postOrderHelper(node.right);
        System.out.print(formatNode(node) + " ");
    }

    private void printTreeHelper(Node node, String indent, boolean isLast) {
        System.out.println(indent + (isLast ? "└── " : "├── ") + formatNode(node));
        String childIndent = indent + (isLast ? "    " : "│   ");

        if (node.left != nil || node.right != nil) {
            if (node.right != nil) {
                printTreeHelper(node.right, childIndent, node.left == nil);
            } else {
                System.out.println(childIndent + "├── (R: NIL)");
            }
            if (node.left != nil) {
                printTreeHelper(node.left, childIndent, true);
            } else {
                System.out.println(childIndent + "└── (L: NIL)");
            }
        }
    }

    private String formatNode(Node node) {
        return node.key + "(" + (node.color == Color.RED ? "R" : "B") + ")";
    }
}

public class RedBlackTreeApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        Random random = new Random();

        while (true) {
            System.out.println("\n=== ЧЕРВОНО-ЧОРНЕ ДЕРЕВО ===");
            System.out.println("1. Заповнити випадковими числами у довільному порядку");
            System.out.println("2. Заповнити випадковими числами, впорядкованими за зростанням");
            System.out.println("3. Ввести числа вручну з клавіатури (з додаванням та видаленням)");
            System.out.println("0. Вихід");
            System.out.print("Оберіть режим: ");

            int choice = readInt(scanner);
            if (choice == 0) {
                System.out.println("Роботу завершено.");
                break;
            }

            switch (choice) {
                case 1 -> {
                    int[] values = generateUniqueRandomArray(readCount(scanner), random);
                    System.out.println("Порядок додавання (довільний): " + Arrays.toString(values));
                    RedBlackTree tree = buildTree(values);
                    showTreeAndTraversals(tree);
                    offerDeletion(scanner, tree);
                }
                case 2 -> {
                    int[] values = generateUniqueRandomArray(readCount(scanner), random);
                    Arrays.sort(values);
                    System.out.println("Порядок додавання (за зростанням): " + Arrays.toString(values));
                    RedBlackTree tree = buildTree(values);
                    showTreeAndTraversals(tree);
                    offerDeletion(scanner, tree);
                }
                case 3 -> runManualMode(scanner);
                default -> System.out.println("Неправильний пункт меню. Спробуйте ще раз.");
            }
        }
    }

    private static int readCount(Scanner scanner) {
        while (true) {
            System.out.print("Кількість елементів (1..50): ");
            int count = readInt(scanner);
            if (count >= 1 && count <= 50) {
                return count;
            }
            System.out.println("Введіть число від 1 до 50.");
        }
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Помилка формату. Введіть ціле число: ");
            }
        }
    }

    private static int[] generateUniqueRandomArray(int count, Random random) {
        int[] arr = new int[count];
        int filled = 0;
        while (filled < count) {
            int candidate = random.nextInt(1, 100);
            boolean exists = false;
            for (int i = 0; i < filled; i++) {
                if (arr[i] == candidate) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                arr[filled++] = candidate;
            }
        }
        return arr;
    }

    private static RedBlackTree buildTree(int[] values) {
        RedBlackTree tree = new RedBlackTree();
        for (int value : values) {
            tree.insert(value);
        }
        return tree;
    }

        private static void showTreeAndTraversals(RedBlackTree tree) {
        System.out.println("\nСтруктура дерева (зверху — праве піддерево, знизу — ліве):");
        tree.printTree();
        System.out.print("Симетричний обхід (In-Order):  ");
        tree.printInOrder();
        System.out.print("Прямий обхід (Pre-Order):      ");
        tree.printPreOrder();
        System.out.print("Зворотний обхід (Post-Order):  ");
        tree.printPostOrder();
    }

    private static void offerDeletion(Scanner scanner, RedBlackTree tree) {
        while (true) {
            System.out.print("\nБажаєте видалити вузол? Введіть число (або порожній рядок для повернення в меню): ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return;
            }
            try {
                int key = Integer.parseInt(line);
                if (tree.delete(key)) {
                    System.out.println("Вузол " + key + " видалено.");
                    showTreeAndTraversals(tree);
                } else {
                    System.out.println("Вузол " + key + " не знайдено.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Некоректне ціле число.");
            }
        }
    }

    private static void runManualMode(Scanner scanner) {
        RedBlackTree tree = new RedBlackTree();
        System.out.print("Введіть цілі числа через пробіл для початкового заповнення: ");
        String initialLine = scanner.nextLine().trim();
        if (!initialLine.isEmpty()) {
            String[] tokens = initialLine.split("\\s+");
            System.out.print("Додано у порядку: ");
            for (String token : tokens) {
                try {
                    int val = Integer.parseInt(token);
                    if (tree.insert(val)) {
                        System.out.print(val + " ");
                    }
                } catch (NumberFormatException e) {
                    System.out.print("[пропущено: " + token + "] ");
                }
            }
            System.out.println();
        }
        showTreeAndTraversals(tree);

        while (true) {
            System.out.println("\nДії: 1 — додати число, 2 — видалити число, 3 — показати дерево, 0 — назад");
            System.out.print("Ваш вибір: ");
            int op = readInt(scanner);
            if (op == 0) {
                return;
            } else if (op == 1) {
                System.out.print("Число для додавання: ");
                int key = readInt(scanner);
                System.out.println(tree.insert(key) ? "Додано " + key : "Число " + key + " вже є в дереві.");
                showTreeAndTraversals(tree);
            } else if (op == 2) {
                System.out.print("Число для видалення: ");
                int key = readInt(scanner);
                System.out.println(tree.delete(key) ? "Видалено " + key : "Число " + key + " не знайдено.");
                showTreeAndTraversals(tree);
            } else if (op == 3) {
                showTreeAndTraversals(tree);
            } else {
                System.out.println("Неправильна команда.");
            }
        }
    }
}
