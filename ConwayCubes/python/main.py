ALIVE = set("#1*Oo")  # characters that count as a live cell; anything else is dead


def read_grid():
    n, m = map(int, input().split())
    grid = []
    while len(grid) < n:
        line = input().strip()
        if not line:
            continue  # skip blank lines
        cells = line.split() if " " in line else list(line)
        if len(cells) != m:
            raise ValueError(f"Row {len(grid)} has {len(cells)} cells, expected {m}")
        grid.append([c in ALIVE for c in cells])
    return grid


# The 26 offsets to a cell's neighbors: every (dx, dy, dz) in {-1, 0, 1}^3
# except (0, 0, 0).
NEIGHBOR_OFFSETS = [
    (dx, dy, dz)
    for dx in (-1, 0, 1)
    for dy in (-1, 0, 1)
    for dz in (-1, 0, 1)
    if (dx, dy, dz) != (0, 0, 0)
]


def print_grid(active):
    """Print every z slice that has an active cube, as a grid of # and .

    All slices use the same x and y range, so they line up. The x value of
    each column is printed across the top and the y value of each row down
    the left side."""
    if not active:
        print("(no active cubes)\n")
        return
    x_range = range(min(x for x, _, _ in active), max(x for x, _, _ in active) + 1)
    y_range = range(min(y for _, y, _ in active), max(y for _, y, _ in active) + 1)
    zs = sorted({z for _, _, z in active})

    # Widths so multi-digit and negative labels stay aligned.
    cell_w = max(len(str(x)) for x in x_range)
    label_w = max(len("y"), max(len(str(y)) for y in y_range))

    header = "y\\x".rjust(label_w + 2) + " " + " ".join(str(x).rjust(cell_w) for x in x_range)
    for z in zs:
        print(f"z={z}")
        print(header)
        for y in y_range:
            cells = " ".join(
                ("#" if (x, y, z) in active else ".").rjust(cell_w)
                for x in x_range
            )
            print(f"{str(y).rjust(label_w + 2)} {cells}")
        print()


def step(active):
    """Advance the 3D grid by one cycle and return the new set of active cubes.

    - An active cube stays active if exactly 2 or 3 of its 26 neighbors are active.
    - An inactive cube becomes active if exactly 3 of its neighbors are active.
    All cubes update simultaneously: counts are taken from the old set only.
    """
    # Each active cube adds 1 to the count of every one of its neighbors.
    # Only cubes that touch at least one active cube can be active next cycle,
    # so these are the only cubes we need to check.
    counts = {}
    for x, y, z in active:
        for dx, dy, dz in NEIGHBOR_OFFSETS:
            cell = (x + dx, y + dy, z + dz)
            counts[cell] = counts.get(cell, 0) + 1

    new_active = {
        cell
        for cell, n in counts.items()
        if n == 3 or (n == 2 and cell in active)
    }
    print_grid(new_active)
    return new_active


grid = read_grid()
rows, cols = len(grid), len(grid[0])

# Set of active cube coordinates (x, y, z). The input grid is the z = 0 slice.
active = {(x, y, 0) for y, row in enumerate(grid) for x, alive in enumerate(row) if alive}

for i in range(6):
    print(f"After {i} cycles:")
    active = step(active)
print(len(active))
