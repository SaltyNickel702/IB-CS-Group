import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

public class Tree {
	BinNode first;
	
	void put(BinNode node) { // Would have been cleaner if recursive per node
		int ID = node.ID;
		if (first == null)
		{
			first = node;
			return;
		}
		BinNode curNode = first;
		while (true) {
			if (curNode.ID < ID)
			{
				if (curNode.right == null)
				{
					curNode.right = node;
					System.out.println("Right: " + ID);
					return;
				}
				curNode = curNode.right;
			} else if (curNode.ID < ID)
			{
				if (curNode.left == null)
				{
					curNode.left = node;
					System.out.println("Left: " + ID);

					return;
				}
				curNode = curNode.left;
			} else return;
		}
	}
	Value get (int ID){
		BinNode node = first;
		while (true)
		{
			if (node.ID < ID)
			{
				if (node.right == null) return new Value("");
				node = node.right;
			} else if (node.ID > ID)
			{
				if (node.left == null) return new Value("");
				node = node.left;
			} else return node.val;
		}
	}

	void delete (int ID) {
		BinNode node = first;
		BinNode previousNode = null;
		while (true)
		{
			if (node.ID < ID)
			{
				if (node.right == null) return;
				previousNode = node;
				node = node.right;
			} else if (node.ID > ID)
			{
				if (node.left == null) return;
				previousNode = node;
				node = node.left;
			} else {
				previousNode.left = node.left;
				this.put(node.right);
			}
		}
	}

	void load (String fileName) {
		try {
            String content = Files.readString(Path.of(fileName));
			ArrayList<String> entries = new ArrayList<>(Arrays.asList(content.split("\n")));
			for (String e : entries) {
				ArrayList<String> pair = new ArrayList<>(Arrays.asList(e.split(",")));
				try {
					int ID = Integer.parseInt(pair.get(0));
					String name = pair.get(1);

					Value v = new Value(name);
					BinNode b = new BinNode(ID,v);
					this.put(b);
				} catch (NumberFormatException err) {
				}
			}
		} catch (IOException e) {
            e.printStackTrace();
        }
	}
}
