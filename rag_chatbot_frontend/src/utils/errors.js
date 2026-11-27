import { errorMessages, UNEXPECTED_ERROR_MESSAGE, VALIDATION_ERROR } from "../constants/errors.js";

export const groupFieldErrorCodes = (detail) => {
    const codesByField = {};
    for (const { field, code } of detail) {
        codesByField[field] = [...(codesByField[field] ?? []), code];
    }
    return codesByField;
};

export const getErrorMessage = (error) => {
    return errorMessages[error.response?.data?.code] ?? UNEXPECTED_ERROR_MESSAGE;
};

export const getFieldErrorText = (error, fields) => {
    const errorBody = error.response?.data;
    if (errorBody?.code !== VALIDATION_ERROR) {
        return getErrorMessage(error);
    }
    const codesByField = groupFieldErrorCodes(errorBody.detail);
    return fields
        .flatMap(field => codesByField[field] ?? [])
        .map(code => errorMessages[code])
        .join("\n");
};
