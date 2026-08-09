# Canvas Drawing Program

## Requirements

Java 11 or later is required because the application uses `String.repeat`.

## Run

From the project root:

```bash
./start.sh
```

The program accepts one command per line and prints the canvas after every successful drawing command. Enter `Q` to quit.

## Commands

- `C w h`: create a canvas of width `w` and height `h`.
- `L x1 y1 x2 y2`: draw a horizontal or vertical line with `x`.
- `R x1 y1 x2 y2`: draw a rectangle from the upper-left to lower-right corner with `x`.
- `B x y c`: fill the connected region containing `(x,y)` with the one-character colour `c`.
- `Q`: quit.

Coordinates are one-based. Drawing commands require an existing canvas. Invalid commands, non-positive dimensions, out-of-bounds coordinates, diagonal lines, reversed rectangles, and multi-character colours are rejected with an error while the program continues running.

## Test

```bash
./start.sh --test
```

The test run is stateless and does not create persistent application data.
