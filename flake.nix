{
  description = "Type-check ClojureScript Reagent and npm interop with TypeScript 7.1 and cljsound";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";
    flake-parts.url = "github:hercules-ci/flake-parts";
    treefmt-nix = {
      url = "github:numtide/treefmt-nix";
      inputs.nixpkgs.follows = "nixpkgs";
    };
    rust-cljsound = {
      url = "github:conao3/rust-cljsound/v0.5.0";
      inputs.nixpkgs.follows = "nixpkgs";
      inputs.flake-parts.follows = "flake-parts";
      inputs.treefmt-nix.follows = "treefmt-nix";
    };
  };

  outputs =
    inputs:
    inputs.flake-parts.lib.mkFlake { inherit inputs; } {
      imports = [ inputs.treefmt-nix.flakeModule ];
      systems = [
        "x86_64-linux"
        "aarch64-darwin"
      ];
      perSystem =
        { pkgs, system, ... }:
        let
          cljsound = inputs.rust-cljsound.packages.${system}.default;
        in
        {
          packages.default = cljsound;
          devShells.default = pkgs.mkShell {
            packages = with pkgs; [
              (inputs.rust-cljsound.packages.${system}.default.overrideAttrs { doCheck = false; })
              clj-kondo
              clojure
              gnumake
              jdk25_headless
              nodejs
              pnpm
            ];
          };
          treefmt.programs.nixfmt.enable = true;
        };
    };
}
