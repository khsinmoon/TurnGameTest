package org.example.usecase.commands;

import org.example.domain.model.Position;

public record MovePieceCMD(String pieceId, Position to) implements Command {
}