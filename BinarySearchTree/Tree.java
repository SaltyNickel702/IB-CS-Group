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
					//System.out.println("Right: " + ID);
					return;
				}
				curNode = curNode.right;
			} else if (curNode.ID > ID)
			{
				if (curNode.left == null)
				{
					curNode.left = node;
					//System.out.println("Left: " + ID);

					return;
				}
				curNode = curNode.left;
			} else return;
		}
	}
	Value get (int ID){
		BinNode node = first;
		if (node == null) return new Value("");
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
		// Find the node and its parent
		while (node != null && node.ID != ID)
		{
			previousNode = node;
			node = (node.ID < ID) ? node.right : node.left;
		}
		if (node == null) return; // not found

		// The left child takes the deleted node's spot.
		// If there is no left child, the right child takes the spot instead.
		BinNode replacement;
		if (node.left == null)
		{
			replacement = node.right;
		} else {
			replacement = node.left;
			// Every ID on the right side is bigger than every ID on the left side,
			// so the whole right subtree hangs off the largest node on the left
			// (keep going right until there is no right child).
			if (node.right != null)
			{
				BinNode largest = node.left;
				while (largest.right != null) largest = largest.right;
				largest.right = node.right;
			}
		}

		// Connect the replacement to the deleted node's parent
		if (previousNode == null) first = replacement;
		else if (previousNode.left == node) previousNode.left = replacement;
		else previousNode.right = replacement;
	}

	void load (String fileName) {
		try {
            String content = Files.readString(Path.of(fileName));
			ArrayList<String> entries = new ArrayList<>(Arrays.asList(content.split("\n")));
			for (String e : entries) {
				ArrayList<String> pair = new ArrayList<>(Arrays.asList(e.split(",")));
				try {
					if (pair.size() < 2) continue; // skip blank/malformed lines
					int ID = Integer.parseInt(pair.get(0).trim());
					String name = pair.get(1).trim(); // trim also strips Windows "\r"

					Value v = new Value(name);
					BinNode b = new BinNode(ID,v);
					this.put(b);
				} catch (NumberFormatException err) {
				}
			}
		} catch (IOException e) {
            System.err.println("Could not read " + fileName + ": " + e.getMessage());
        }
	}
}
