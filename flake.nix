{
  description = "Project Lombok";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs =
    { nixpkgs, ... }:
    let
      systems = [
        "x86_64-linux"
        "aarch64-linux"
        "x86_64-darwin"
        "aarch64-darwin"
      ];
      forAllSystems = f: nixpkgs.lib.genAttrs systems (system: f nixpkgs.legacyPackages.${system});
    in
    {
      packages = forAllSystems (
        pkgs:
        let
          lombok = pkgs.callPackage ./nix/package.nix { };
        in
        {
          default = lombok;
          inherit lombok;
        }
      );
      devShells = forAllSystems (pkgs: {
        default = pkgs.mkShellNoCC {
          packages = [
            pkgs.jdk25
            pkgs.ant
            pkgs.python3
          ];
          JAVA_HOME = "${pkgs.jdk25}";
        };
      });
      formatter = forAllSystems (pkgs: pkgs.nixfmt);
    };
}
