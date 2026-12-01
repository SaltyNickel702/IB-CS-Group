public class Tree {
	BinNode first;
	
	void add(BinNode node)
	{
		int ID = node.ID;
		BinNode curNode = first;
		while (true)
		{
			if (curNode.ID < ID) {
				if (curNode.right == null) {
					curNode.right = node;
					return;
				}
				if 
			}
		}
	}
	Value request (int ID){

	}

	void save (String rel);
	void load (String rel);
}
