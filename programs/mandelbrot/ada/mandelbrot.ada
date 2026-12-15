-- The Computer Language Benchmarks Game
-- https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
--
-- Contributed by Jim Rogers
-- Fixed by Pascal Obry on 2005/03/21
-- Modified Experimental version suggested by Pascal Obry
--
-- croftlang/benchmarks: works out eight points at a time, as the Rust #1
-- program does: the eight points of a byte start at z = c and take each
-- step together, a bit is set for each point whose |z|^2 passes 4, and the
-- byte stops after 50 steps or once all eight have escaped. The width has
-- to be a multiple of 8. The original worked out one point at a time.

with GNAT.IO;          use GNAT.IO;
with Ada.Command_Line; use Ada.Command_Line;
with Interfaces;       use Interfaces;

procedure Mandelbrot is
   type Real is digits 15;
   type Eight is array (0 .. 7) of Real;
   Iter                   : constant := 50;
   Limit                  : constant := 4.0;
   Width, Height          : Positive;
   Escaped                : Unsigned_8;
   Cr, Zr, Zi             : Eight;
   Ci, Tr, Ti             : Real;
begin
   Width := Positive'Value (Argument (1));

   Height := Width;

   Put_Line ("P4");
   Put_Line (Argument (1) & " " & Argument (1));

   for Y in 0 .. Height - 1 loop
      Ci := 2.0 * Real (Y) / Real (Height) - 1.0;
      for X in 0 .. Width / 8 - 1 loop
         for K in Eight'Range loop
            Cr (K) := 2.0 * Real (8 * X + K) / Real (Width) - 1.5;
            Zr (K) := Cr (K);
            Zi (K) := Ci;
         end loop;

         Escaped := 0;
         for I in 1 .. Iter loop
            for K in Eight'Range loop
               Tr := Zr (K) * Zr (K);
               Ti := Zi (K) * Zi (K);
               if Tr + Ti > Limit then
                  Escaped := Escaped or Shift_Right (16#80#, K);
               end if;
               Zi (K) := 2.0 * Zr (K) * Zi (K) + Ci;
               Zr (K) := Tr - Ti + Cr (K);
            end loop;
            exit when Escaped = 16#FF#;
         end loop;

         Put (Character'Val (not Escaped));
      end loop;
   end loop;
end Mandelbrot;
