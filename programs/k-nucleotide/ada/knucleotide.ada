--  The Computer Language Benchmarks Game
--  https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
--
--  Contributed by Martin Krischik
--  Modified by Georg Bauhaus and Jonathan Parker
--
--  croftlang/benchmarks: rewritten to the reference, keeping the program's
--  name and its authors. One thread counts each length in turn, where a task
--  for each length counted and a protected Printer put their output in
--  order. The letters are read with Ada.Text_IO.Get_Line and coded as they
--  come as (letter / 2) mod 4, so A 0, C 1, T 2 and G 3, into an array that
--  doubles as it fills, where they were kept as letters in an
--  Unbounded_String read through a Line_IO package of the program's own.
--  Each run is keyed by a 64-bit modular number moved on a letter at a time,
--  counted in an Ada.Containers.Hashed_Maps map that grows as it needs,
--  where each run's letters were a String_Fragments key in a GNAT.HTable of
--  a size fixed for each length, with the program's own hash.

with Ada.Text_IO;            use Ada.Text_IO;
with Ada.Integer_Text_IO;
with Ada.Long_Float_Text_IO;
with Ada.Containers.Hashed_Maps;
with Ada.Containers.Generic_Array_Sort;
with Ada.Unchecked_Deallocation;

procedure KNucleotide is

   use type Ada.Containers.Hash_Type;

   --  A run of up to 32 letters, two bits a letter.
   type Key_Type is mod 2**64;

   type Code is mod 2**8;
   type Code_Array is array (Positive range <>) of Code;
   type Code_Access is access Code_Array;
   procedure Free is new Ada.Unchecked_Deallocation (Code_Array, Code_Access);

   function Hash (Key : Key_Type) return Ada.Containers.Hash_Type is
     (Ada.Containers.Hash_Type'Mod (Key));

   package Count_Maps is new Ada.Containers.Hashed_Maps
     (Key_Type        => Key_Type,
      Element_Type    => Natural,
      Hash            => Hash,
      Equivalent_Keys => "=");

   Letters : constant String (1 .. 4) := "ACTG";

   --  A letter's code: A, C, T and G differ in the two bits above the lowest.
   function To_Code (Letter : Character) return Code is
     (Code ((Character'Pos (Letter) / 2) mod 4));

   --  The letters of sequence THREE, as codes in Sequence (1 .. Length).
   procedure Read_Sequence (Sequence : out Code_Access; Length : out Natural) is
      Line     : String (1 .. 256);
      Last     : Natural;
   begin
      Sequence := new Code_Array (1 .. 1_048_576);
      Length := 0;
      loop
         Get_Line (Line, Last);
         exit when Last >= 6 and then Line (1 .. 6) = ">THREE";
      end loop;

      while not End_Of_File loop
         Get_Line (Line, Last);
         exit when Last >= 1 and then Line (1) = '>';

         if Length + Last > Sequence'Length then
            declare
               Bigger : constant Code_Access :=
                 new Code_Array (1 .. 2 * Sequence'Length);
            begin
               Bigger (1 .. Length) := Sequence (1 .. Length);
               Free (Sequence);
               Sequence := Bigger;
            end;
         end if;

         for I in 1 .. Last loop
            Sequence (Length + I) := To_Code (Line (I));
         end loop;
         Length := Length + Last;
      end loop;
   end Read_Sequence;

   --  How many times each run of Length letters is in Sequence.
   procedure Count
     (Sequence : Code_Array;
      Length   : Positive;
      Counts   : in out Count_Maps.Map)
   is
      Mask     : constant Key_Type := 2 ** (2 * Length) - 1;
      Key      : Key_Type := 0;
      Position : Count_Maps.Cursor;
      Inserted : Boolean;
   begin
      for I in Sequence'First .. Sequence'First + Length - 2 loop
         Key := Key * 4 + Key_Type (Sequence (I));
      end loop;

      for I in Sequence'First + Length - 1 .. Sequence'Last loop
         Key := (Key * 4 + Key_Type (Sequence (I))) and Mask;
         Counts.Insert (Key, 0, Position, Inserted);
         Counts.Replace_Element (Position, Count_Maps.Element (Position) + 1);
      end loop;
   end Count;

   function To_Letters (Key : Key_Type; Length : Positive) return String is
      Result : String (1 .. Length);
      Rest   : Key_Type := Key;
   begin
      for I in reverse Result'Range loop
         Result (I) := Letters (Integer (Rest mod 4) + 1);
         Rest := Rest / 4;
      end loop;
      return Result;
   end To_Letters;

   type Tally is record
      Key   : Key_Type;
      Count : Natural;
   end record;

   type Tally_Array is array (Positive range <>) of Tally;

   --  The most first, and then by key.
   function Before (Left, Right : Tally) return Boolean is
     (Left.Count > Right.Count
      or else (Left.Count = Right.Count and then Left.Key < Right.Key));

   procedure Sort is new Ada.Containers.Generic_Array_Sort
     (Index_Type   => Positive,
      Element_Type => Tally,
      Array_Type   => Tally_Array,
      "<"          => Before);

   --  Each run of Length letters with its share of them all, the most first.
   procedure Write_Shares (Sequence : Code_Array; Length : Positive) is
      Counts : Count_Maps.Map;
      Total  : constant Long_Float := Long_Float (Sequence'Length - Length + 1);
   begin
      Count (Sequence, Length, Counts);

      declare
         Tallies : Tally_Array (1 .. Natural (Counts.Length));
         Next    : Positive := 1;
      begin
         for Position in Counts.Iterate loop
            Tallies (Next) := (Count_Maps.Key (Position), Count_Maps.Element (Position));
            Next := Next + 1;
         end loop;
         Sort (Tallies);

         for T of Tallies loop
            Put (To_Letters (T.Key, Length) & " ");
            Ada.Long_Float_Text_IO.Put
              (100.0 * Long_Float (T.Count) / Total, Fore => 1, Aft => 3, Exp => 0);
            New_Line;
         end loop;
      end;
      New_Line;
   end Write_Shares;

   --  How many times Letters_Run is in Sequence.
   procedure Write_Count (Sequence : Code_Array; Letters_Run : String) is
      Counts   : Count_Maps.Map;
      Key      : Key_Type := 0;
      Position : Count_Maps.Cursor;
      Found    : Natural := 0;
   begin
      Count (Sequence, Letters_Run'Length, Counts);
      for Letter of Letters_Run loop
         Key := Key * 4 + Key_Type (To_Code (Letter));
      end loop;
      Position := Counts.Find (Key);
      if Count_Maps.Has_Element (Position) then
         Found := Count_Maps.Element (Position);
      end if;
      Ada.Integer_Text_IO.Put (Found, Width => 0);
      Put (ASCII.HT & Letters_Run);
      New_Line;
   end Write_Count;

   Sequence : Code_Access;
   Length   : Natural;

begin
   Read_Sequence (Sequence, Length);
   Write_Shares (Sequence (1 .. Length), 1);
   Write_Shares (Sequence (1 .. Length), 2);
   Write_Count (Sequence (1 .. Length), "GGT");
   Write_Count (Sequence (1 .. Length), "GGTA");
   Write_Count (Sequence (1 .. Length), "GGTATT");
   Write_Count (Sequence (1 .. Length), "GGTATTTTAATT");
   Write_Count (Sequence (1 .. Length), "GGTATTTTAATTTATAGT");
end KNucleotide;
