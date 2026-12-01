import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

public class Tree {
	BinNode first;
	
	void add(BinNode node) // Would have been cleaner if recursive per node
	{
		int ID = node.ID;
		BinNode curNode = first;
		while (true)
		{
			if (curNode.ID < ID)
			{
				if (curNode.right == null)
				{
					curNode.right = node;
					return;
				}
				curNode = curNode.right;
			} else if (curNode.ID < ID)
			{
				if (curNode.left == null)
				{
					curNode.left = node;
					return;
				}
				curNode = curNode.left;
			} else return;
		}
	}
	Value request (int ID){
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
					this.add(b);
				} catch (NumberFormatException err) {
				}
			}
		} catch (IOException e) {
            e.printStackTrace();
        }
	}
}
